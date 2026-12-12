# Banco Cloud Native - actualización Fase 1

Este paquete contiene una primera mejora del proyecto base enviado el 11 de diciembre de 2026. Se conserva la estructura existente y se modifican solo los archivos necesarios para reforzar la arquitectura local y la seguridad.

## Cambios incluidos

1. Kafka pasa a un ZooKeeper y tres brokers, con listeners internos/externos y volúmenes persistentes.
2. Kafka UI se conecta a los tres brokers.
3. Los tópicos de Usuarios y Cajeros y sus DLT se declaran con 3 particiones y factor de réplica 3.
4. Las conexiones Kafka y RabbitMQ pasan a aceptar variables de entorno.
5. RabbitMQ pasa de un único contenedor a dos nodos con descubrimiento estático de peers y dos consolas de administración.
6. Los tres microservicios de dominio y ambos administradores validan JWT; el BFF reenvía el Bearer token en sus llamadas internas.
7. El BFF valida firma, expiración, issuer y la audiencia configurada.
8. RabbitMQ declara un exchange Topic además de los exchanges Direct; el administrador RabbitMQ permite crear y enlazar exchanges `direct` o `topic`.
9. El productor Kafka de Usuarios registra confirmación o error real del broker.
10. Se agregan guías de arquitectura local y despliegue AWS, además de una plantilla CloudFormation para API Gateway HTTP API.
11. Los administradores RabbitMQ y Kafka ahora requieren JWT, y se valida la configuración básica al crear tópicos.

## Antes de aplicar
- Haz una copia de seguridad de tu carpeta y conserva tu carpeta `.git`.
- No sobrescribas archivos `.env` locales. El ZIP no incluye archivos `.env` reales.
- Después de extraer los cambios, revisa `keycloak/.env` y crea uno desde `.env.example` si no existe.

## Orden de verificación en Windows
1. En VS Code abre la raíz del proyecto.
2. Ejecuta `start-all.bat`.
3. Comprueba `docker exec banco-cloud-rabbitmq-1 rabbitmqctl cluster_status` y confirma que aparecen ambos nodos.
4. Comprueba los tres brokers Kafka desde las instrucciones de `README-ARQUITECTURA-LOCAL.md`.
5. Ejecuta `mvnw.cmd clean compile` en cada servicio Java y `npm run build` en Angular.
6. Prueba login Keycloak y llamadas al BFF con Bearer token. Los endpoints directos de Usuarios/Sucursales/Cajeros ahora exigen JWT.

## Importante sobre la defensa
Este cambio mejora el código y la infraestructura local, pero no crea recursos AWS por sí solo. Aún debes desplegar el API Gateway, Keycloak con URL HTTPS pública, RDS PostgreSQL, frontend y backend en cloud y guardar capturas de evidencia. Lee `README-AWS-ENTREGA.md`.

## Verificación de esta preparación
Se validó la sintaxis YAML de los compose y la estructura XML de los POM. No fue posible ejecutar Maven ni Docker en el entorno de preparación: el Maven Wrapper no pudo descargar Maven desde Maven Central y Docker CLI no está instalado aquí. Por lo tanto, compila y prueba en tu PC antes de enviar el commit.
