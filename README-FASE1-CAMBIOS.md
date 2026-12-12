# Banco Cloud Native - mejoras de preparación EFT DSY1107

Esta fase actualiza el proyecto para acercarlo a la pauta final. No reemplaza la configuración real de AWS ni demuestra por sí sola que el clúster esté funcionando: es necesario ejecutar las pruebas indicadas.

## Cambios incluidos

- Kafka pasa de 2 a 3 brokers; los tópicos de Usuarios y Cajeros y sus DLT quedan configurados con 3 particiones y factor de replicación 3. Se conserva 1 Zookeeper: la pauta final solicita Zookeeper y brokers, pero no fija tres Zookeeper.
- Kafka UI se conecta a los tres brokers.
- RabbitMQ pasa a dos nodos con peer discovery estático y cookie compartida para formar un clúster.
- Los microservicios y administradores pueden conectarse a ambos nodos RabbitMQ mediante `RABBIT_ADDRESSES`.
- Se agrega un exchange RabbitMQ de tipo `topic` en Usuarios; se conservan los exchanges `direct` de los tres dominios.
- RabbitAdmin permite crear exchanges `direct` o `topic` y crear/eliminar sus bindings.
- BFF y microservicios de negocio validan JWT; el BFF reenvía el Bearer token a Usuarios, Sucursales y Cajeros. Los administradores RabbitMQ y Kafka también requieren JWT.
- Se agregan validaciones de nombre y límites para crear tópicos en Kafka Admin.
- Se agrega una plantilla CloudFormation para API Gateway HTTP API con authorizer JWT de Keycloak.
- Se agregan guías de trabajo local y de despliegue AWS.

## Antes de ejecutar

1. Conserva una copia de seguridad de tu carpeta actual.
2. No reemplaces tu `.git` ni tu `keycloak/.env` local.
3. Asegúrate de que `keycloak/.env` existe y contiene contraseñas propias. Si no existe, copia `keycloak/.env.example` como `.env` y edita los valores.
4. Abre PowerShell en la carpeta raíz del proyecto.

## Validación de Docker Compose

```powershell
docker compose -f .\rabbitmq\compose.yaml config
docker compose -f .\kafka\compose.yaml config
docker compose -f .\kafka-ui\compose.yaml config
docker compose -f .\db\compose.yaml config
docker compose -f .\keycloak\compose.yaml config
```

## Arranque local

Ejecuta `start-all.bat` desde la raíz. El script espera dos nodos RabbitMQ, tres brokers Kafka y después inicia los microservicios y Angular. En la primera ejecución, el script puede crear `keycloak/.env` desde el ejemplo y detenerse para que edites las contraseñas; vuelve a ejecutarlo después.

Puertos de administración: RabbitMQ nodo 1 `http://localhost:15672`, nodo 2 `http://localhost:15673`, Kafka UI `http://localhost:8088`, Keycloak `http://localhost:8180`.

## Verificar clúster RabbitMQ

```powershell
docker exec banco-cloud-rabbitmq-1 rabbitmqctl cluster_status
docker exec banco-cloud-rabbitmq-2 rabbitmqctl cluster_status
```

Los dos nodos deben aparecer en la lista de miembros del clúster. La consola web del nodo 1 también debe mostrar los dos nodos.

## Verificar Kafka

```powershell
docker exec banco-kafka-1 kafka-broker-api-versions --bootstrap-server kafka-1:29092
docker exec banco-kafka-1 kafka-topics --bootstrap-server kafka-1:29092 --describe --topic banco.usuarios.eventos
docker exec banco-kafka-1 kafka-topics --bootstrap-server kafka-1:29092 --describe --topic banco.cajeros.eventos
```

Los dos tópicos principales deben mostrar 3 particiones y réplicas distribuidas entre los brokers 1, 2 y 3. Las DLT son tópicos adicionales para los mensajes fallidos.

## Compilar backend y frontend

Ejecuta en cada carpeta de backend (`banco-cloud-usuarios`, `banco-cloud-sucursales`, `banco-cloud-cajeros`, `banco-cloud-bff`, `banco-cloud-rabbit-admin`, `banco-cloud-kafka-admin`):

```powershell
.\mvnw.cmd clean verify
```

En `banco-cloud-frontend`:

```powershell
npm ci
npm run build
```

## Seguridad local

Las peticiones HTTP a los microservicios y administradores ahora requieren `Authorization: Bearer <access_token>` de Keycloak. En Keycloak crea un Audience Mapper para el cliente `banco-cloud-frontend`, incluido en el access token, con audiencia `banco-cloud-frontend`. El BFF valida issuer y audience y reenvía el token a los microservicios.

Los endpoint de administración no deben exponerse directamente a Internet; limita el acceso por red o publícalos solo detrás del API Manager con JWT.

## AWS

- `aws/api-gateway-http-api.yaml` crea HTTP API, integración proxy al BFF, rutas `/api` y `/api/{proxy+}`, JWT authorizer y CORS.
- `README-AWS-ENTREGA.md` explica RDS, Keycloak público, despliegue de frontend/backend y evidencias.
- El template no crea una EC2, RDS, Keycloak ni frontend. Debes desplegar esos componentes, reemplazar URLs y ejecutar pruebas con tokens reales.

## Limitaciones de verificación

Los archivos XML/POM y YAML se revisaron estructuralmente. En el entorno de preparación no fue posible completar una compilación Maven ni ejecutar Docker Compose; debes ejecutar los comandos anteriores en tu PC y corregir cualquier error de versión, dependencia o arranque que aparezca. No presentes el clúster como funcional hasta confirmar `cluster_status` y el estado de las réplicas de Kafka.
