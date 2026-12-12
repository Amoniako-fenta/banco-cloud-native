# Banco Cloud Native - DSY1107

Proyecto empresarial distribuido para la Evaluación Final Transversal de Desarrollo Cloud Native I.

## Componentes

| Componente | Carpeta | Puerto local |
|---|---|---:|
| Frontend Angular | `banco-cloud-frontend` | 4200 |
| BFF Spring Boot | `banco-cloud-bff` | 8084 |
| Usuarios | `banco-cloud-usuarios` | 8081 |
| Sucursales | `banco-cloud-sucursales` | 8082 |
| Cajeros | `banco-cloud-cajeros` | 8083 |
| RabbitMQ Admin | `banco-cloud-rabbit-admin` | 8085 |
| Kafka Admin | `banco-cloud-kafka-admin` | 8086 |
| Keycloak | `keycloak` | 8180 |
| RabbitMQ Management nodo 1 | `rabbitmq` | 15672 |
| RabbitMQ Management nodo 2 | `rabbitmq` | 15673 |
| Kafka UI | `kafka-ui` | 8088 |

## Inicio local

1. Instala Docker Desktop, JDK 21, Node.js y Git.
2. Copia `keycloak/.env.example` a `keycloak/.env` y reemplaza las contraseñas de ejemplo por claves locales propias. Nunca subas `.env` a GitHub.
3. Ejecuta `start-all.bat` desde la raíz del proyecto.
4. Espera a que cada ventana Spring Boot muestre `Started ...Application` y Angular indique `http://localhost:4200`.

Guías adicionales:

- `README-FASE1-CAMBIOS.md`: cambios y validaciones locales.
- `README-ARQUITECTURA-LOCAL.md`: puertos y pruebas de arquitectura local.
- `README-RABBITMQ.md`: colas, DLQ y exchanges RabbitMQ.
- `README-AWS-ENTREGA.md`: RDS, Keycloak, API Gateway y despliegue cloud.

## Seguridad

La aplicación utiliza Keycloak con realm `banco-cloud`. Las APIs backend requieren Bearer JWT. Para el BFF y los microservicios, configura `KEYCLOAK_ISSUER` y `KEYCLOAK_JWK_SET_URI`. Para validar audience en el BFF, configura `KEYCLOAK_AUDIENCE=banco-cloud-frontend` y crea el Audience Mapper correspondiente en Keycloak.

Las contraseñas, tokens y archivos `.env` son locales y no deben versionarse.

## Mensajería

- RabbitMQ: dos nodos configurados para formar un clúster; colas de Usuarios, Sucursales y Cajeros con DLQ y exchanges Direct. El exchange Topic se declara en la configuración de Usuarios.
- Kafka: un Zookeeper y tres brokers. Usuarios y Cajeros declaran sus tópicos y DLT con 3 particiones y factor de replicación 3.
- Kafka UI: `http://localhost:8088`.

Verifica siempre los nodos, réplicas, colas y consumidores en las interfaces de administración antes de grabar la defensa.
