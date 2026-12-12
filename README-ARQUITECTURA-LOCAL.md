# Banco Cloud Native - arquitectura local actualizada

## Requisitos
- Docker Desktop con al menos 5 GB de RAM asignados para Docker (3 brokers Kafka + ZooKeeper + 2 nodos RabbitMQ + PostgreSQL + Keycloak).
- Java 21 para microservicios Spring Boot.
- Node.js/npm para Angular.

## Arranque
1. En `keycloak`, crea `.env` copiando `.env.example` y completa sus variables.
2. Desde la raíz ejecuta `start-all.bat`.
3. Verifica los contenedores con `docker compose ps` dentro de `kafka`, `rabbitmq`, `db`, `keycloak` y `kafka-ui`.

## Kafka
- ZooKeeper: `localhost:2181`.
- Brokers externos: `localhost:9092`, `localhost:9093`, `localhost:9094`.
- Kafka UI: `http://localhost:8088`.
- Los dos tópicos de negocio se configuran en los microservicios con 3 particiones y RF=3; sus DLT también se declaran con RF=3.

Comprobar brokers:
```powershell
docker exec banco-kafka-1 kafka-broker-api-versions --bootstrap-server kafka-1:29092
docker exec banco-kafka-2 kafka-broker-api-versions --bootstrap-server kafka-2:29093
docker exec banco-kafka-3 kafka-broker-api-versions --bootstrap-server kafka-3:29094
```

## RabbitMQ
- Nodo 1: AMQP `localhost:5672`, Management `http://localhost:15672`.
- Nodo 2: AMQP `localhost:5673`, Management `http://localhost:15673`.
- Usuario/clave local por defecto: `admin` / `admin123` (solo laboratorio local; cámbialos antes de cualquier despliegue público).
- Ambos nodos comparten el mismo Erlang cookie y descubren el clúster mediante `rabbitmq.conf`.

Comprobar el clúster:
```powershell
docker exec banco-cloud-rabbitmq-1 rabbitmqctl cluster_status
docker exec banco-cloud-rabbitmq-2 rabbitmqctl cluster_status
```

## Evidencia exigida para la defensa
- Captura de `rabbitmqctl cluster_status` con los dos nodos.
- RabbitMQ Management mostrando tres colas principales y tres DLQ.
- Exchanges direct y topic con bindings.
- Kafka UI mostrando los dos tópicos de negocio, tres particiones y tres réplicas por partición.
- Prueba de publicación/consumo y reintentos/DLT.

## Importante
La pauta también requiere API Manager cloud, frontend/backend desplegados en cloud, tenant/IDaaS y base de datos cloud. Docker Compose local no demuestra por sí solo esos requisitos; se deben implementar y evidenciar en AWS u otra plataforma cloud aceptada por el docente.

## Variables de conexión para desplegar en contenedores o AWS
Los valores por defecto de `application.properties` están pensados para ejecutar Spring Boot directamente en Windows. Si los microservicios se ejecutan dentro de Docker en la misma red, define:

```text
KAFKA_BOOTSTRAP_SERVERS=kafka-1:29092,kafka-2:29093,kafka-3:29094
RABBIT_ADDRESSES=rabbitmq1:5672,rabbitmq2:5672
```

En AWS usa también `DB_URL`, `DB_USER`, `DB_PASSWORD`, `KEYCLOAK_ISSUER`, `KEYCLOAK_JWK_SET_URI`, `KEYCLOAK_AUDIENCE`, `CORS_ALLOWED_ORIGINS` y las URL privadas de los tres microservicios.
