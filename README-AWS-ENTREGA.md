# Guía de despliegue AWS - Banco Cloud Native

> Esta guía acompaña el código. Los recursos AWS no se crean al subir el repositorio: debes crearlos en tu cuenta, registrar sus URLs y probarlos. No subir contraseñas, tokens ni claves privadas a GitHub.

## 1. Recursos que exige la defensa

- Amazon API Gateway (HTTP API) como API Manager.
- Backend Spring Boot desplegado y accesible desde la integración de API Gateway.
- Frontend Angular desplegado en un origen HTTPS.
- Keycloak/IDaaS accesible por HTTPS, con realm `banco-cloud` y usuario(s) registrados.
- Amazon RDS PostgreSQL para la base de datos de negocio.
- RabbitMQ con dos nodos formando un clúster.
- Kafka con ZooKeeper y al menos tres brokers para que cada uno de los dos tópicos pueda tener factor de réplica 3.
- Kafka UI accesible para demostrar brokers y tópicos.

La pauta exige dos tópicos con 3 particiones y 3 réplicas cada uno; por eso se configuran tres brokers. El documento no exige tres nodos ZooKeeper: exige Zookeeper y brokers.

## 2. Amazon RDS PostgreSQL

1. En AWS Console abre RDS > Create database > PostgreSQL.
2. Para una demostración académica de bajo costo, elige una clase pequeña elegible en tu región y almacenamiento mínimo. Revisa el estimado antes de crearla; evita Multi-AZ si no está pedido.
3. Mantén la base de datos en la misma VPC que la instancia EC2 del backend, preferentemente privada.
4. En el Security Group de RDS permite TCP 5432 únicamente desde el Security Group de EC2, no desde `0.0.0.0/0`.
5. Crea la base `banco_cloud` y anota endpoint, usuario y contraseña fuera de GitHub.

Configura estas variables en el entorno del backend:

```text
DB_URL=jdbc:postgresql://<ENDPOINT_RDS>:5432/banco_cloud
DB_USER=<USUARIO_RDS>
DB_PASSWORD=<CLAVE_RDS>
```

Los tres microservicios de negocio ya leen `DB_URL`, `DB_USER` y `DB_PASSWORD` desde el entorno. La base local de `db/compose.yaml` queda para desarrollo.

## 3. Keycloak como IDaaS

1. Despliega Keycloak en un host público con HTTPS y un nombre DNS estable.
2. Conserva el realm `banco-cloud` y el cliente público `banco-cloud-frontend`.
3. Configura el cliente como OpenID Connect, Standard Flow, PKCE S256, redirect URI del frontend y Web Origins de ese mismo origen.
4. Registra un usuario de prueba y los roles `ADMIN`/`CLIENTE` que utiliza el sistema.
5. En el client scope dedicado de `banco-cloud-frontend`, agrega un mapper de tipo **Audience** con Included Client Audience `banco-cloud-frontend` y activa Add to access token.
6. Inicia sesión y decodifica el access token para comprobar que `iss` coincide exactamente con el issuer público y que `aud` contiene `banco-cloud-frontend`.

Variables de entorno para BFF y microservicios:

```text
KEYCLOAK_ISSUER=https://<DOMINIO_KEYCLOAK>/realms/banco-cloud
KEYCLOAK_JWK_SET_URI=https://<DOMINIO_KEYCLOAK>/realms/banco-cloud/protocol/openid-connect/certs
KEYCLOAK_AUDIENCE=banco-cloud-frontend
```

No uses `localhost` en el issuer de producción: el `iss` del token, el issuer configurado en Spring y el de API Gateway deben ser idénticos.

## 4. AWS API Gateway como API Manager

Se recomienda un **HTTP API** con integración HTTP proxy al BFF.

1. En API Gateway > Create API > HTTP API crea el API `banco-cloud-api`.
2. Crea una integración HTTP proxy cuyo destino sea el endpoint público/HTTPS del BFF (por ejemplo `https://<DOMINIO_BFF>:8084/api/{proxy}`). El backend debe ser alcanzable desde API Gateway.
3. Crea la ruta `ANY /api/{proxy+}` y asóciala a esa integración. Si se necesita la ruta exacta `/api`, créala también.
4. En Authorization crea un authorizer de tipo JWT:
   - Identity source: `$request.header.Authorization`
   - Issuer: `https://<DOMINIO_KEYCLOAK>/realms/banco-cloud`
   - Audience: `banco-cloud-frontend`
5. Asocia el JWT authorizer a la ruta `ANY /api/{proxy+}`. No dejes la ruta pública.
6. Configura CORS en el HTTP API: origen del frontend HTTPS, métodos GET/POST/PUT/DELETE/OPTIONS, headers `Authorization` y `Content-Type`.
7. Despliega en el stage `$default` con auto-deploy.
8. Prueba una llamada sin token (debe ser 401/403) y otra con access token válido (debe llegar al BFF).

Para la integración HTTP proxy con ruta greedy, el path variable `{proxy}` se incorpora a la URI de integración. Revisa el destino exacto y prueba GET/POST/PUT/DELETE después de crear la ruta.

**Seguridad:** no publiques los puertos 8081, 8082, 8083, 8085 ni 8086 a Internet. El frontend solo debe usar API Gateway; el BFF llama a los microservicios por red privada. El BFF también valida JWT y los microservicios de negocio vuelven a validar el JWT reenviado.

## 5. Frontend Angular

Cuando tengas las URLs reales:

- `banco-cloud-frontend/src/environments/environment.prod.ts` debe usar la URL de API Gateway terminada en `/api`.
- `keycloak.url` debe ser el origen HTTPS de Keycloak. Keycloak 26 normalmente se publica en la raíz del host; solo agrega `/auth` si has configurado explícitamente `KC_HTTP_RELATIVE_PATH=/auth`.
- Compila con `npm run build` y publica `dist/` en S3/CloudFront o en el hosting que use el curso.

## 6. Evidencias obligatorias para la defensa

1. Pantalla AWS con API Gateway creado y activo.
2. Rutas e integración HTTP proxy hacia el BFF.
3. JWT authorizer con issuer y audience.
4. Prueba sin JWT rechazada y con JWT válido aceptada.
5. Keycloak realm `banco-cloud`, cliente y usuario registrado.
6. Login Angular, access token válido y llamada a API Gateway.
7. Frontend y backend desplegados y accesibles en cloud.
8. RabbitMQ Management mostrando ambos nodos del clúster.
9. Tres colas principales, cada una con su DLQ.
10. Exchanges `direct` y `topic` con sus bindings.
11. Kafka UI mostrando tres brokers y los dos tópicos con 3 particiones y RF=3.

## 7. Presupuesto

Antes de crear EC2, RDS, IP pública, balanceadores o almacenamiento, revisa el estimador de costos de la región elegida y configura una alerta de facturación. Detén o elimina recursos al terminar la demostración; detener EC2 no elimina automáticamente costos de RDS, volúmenes, IPs reservadas u otros recursos.

## 4.1 Desplegar el API Manager desde CloudFormation

En la raíz del proyecto existe `aws/api-gateway-http-api.yaml`. Este template crea el HTTP API, las rutas `/api` y `/api/{proxy+}`, una integración HTTP proxy con el BFF, CORS y un JWT Authorizer de Keycloak.

Antes de desplegarlo deben existir:

- Un BFF publicado con HTTPS y accesible públicamente desde API Gateway.
- Un Keycloak publicado con HTTPS, realm `banco-cloud` y issuer accesible públicamente.
- Un Audience Mapper en Keycloak que incluya `banco-cloud-frontend` en el access token.
- Un frontend desplegado con un origen HTTPS.

Con AWS CLI configurada en la cuenta y región correctas, desde la raíz del proyecto ejecuta (sustituye los tres dominios):

```powershell
aws cloudformation deploy `
  --template-file .\aws\api-gateway-http-api.yaml `
  --stack-name banco-cloud-native-api `
  --parameter-overrides `
    BffBaseUrl=https://bff.TU-DOMINIO.cl `
    KeycloakIssuer=https://id.TU-DOMINIO.cl/realms/banco-cloud `
    JwtAudience=banco-cloud-frontend `
    FrontendOrigin=https://TU-FRONTEND.cl
```

Obtén la URL creada:

```powershell
aws cloudformation describe-stacks `
  --stack-name banco-cloud-native-api `
  --query "Stacks[0].Outputs"
```

Copia `ApiManagerUrl` en `banco-cloud-frontend/src/environments/environment.prod.ts`, agregando `/api` al final. El BFF debe responder en las rutas `/api/...` esperadas por Angular. Si tu BFF se publica por un ALB o reverse proxy, usa ese origen HTTPS como `BffBaseUrl`.

El template utiliza una integración HTTP proxy con una variable greedy `{proxy+}`, que API Gateway sustituye al reenviar la ruta al backend. Consulta la documentación de AWS para HTTP proxy integrations y rutas con greedy path variables: https://docs.aws.amazon.com/apigateway/latest/developerguide/create-http-proxy-integrations.html

**No ejecutes el despliegue hasta que el BFF y Keycloak tengan URLs HTTPS reales.** Los valores de ejemplo no sirven para una integración activa.
