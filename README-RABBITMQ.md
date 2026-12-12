# RabbitMQ - Banco Cloud

## Arquitectura local
El proyecto levanta un clúster RabbitMQ de dos nodos mediante `rabbitmq/compose.yaml` y `rabbitmq/rabbitmq.conf`.

- Nodo 1: AMQP `localhost:5672`, consola `http://localhost:15672`.
- Nodo 2: AMQP `localhost:5673`, consola `http://localhost:15673`.
- Usuario local: `admin`.
- Clave local por defecto: `admin123` (solo laboratorio; cambiar antes de usar en AWS).

Los microservicios usan ambos nodos mediante `spring.rabbitmq.addresses`.

## Colas y DLQ
Cada dominio dispone de una cola principal y una DLQ:

| Dominio | Cola principal | Exchange principal | DLQ | DLX |
|---|---|---|---|---|
| Usuarios | `banco.usuarios.eventos.queue` | `banco.usuarios.exchange` | `banco.usuarios.eventos.dlq` | `banco.usuarios.dlx` |
| Sucursales | `banco.sucursales.creadas.queue` | `banco.sucursales.exchange` | `banco.sucursales.creadas.dlq` | `banco.sucursales.dlx` |
| Cajeros | `banco.cajeros.creados.queue` | `banco.cajeros.exchange` | `banco.cajeros.creados.dlq` | `banco.cajeros.dlx` |

Los intercambios principales son `direct`. Usuarios además declara el exchange `topic` `banco.cloud.eventos.topic`, enlazado con la cola de usuarios mediante `usuarios.#`.

## Arranque y verificación
Desde la raíz ejecuta `start-all.bat` o inicia únicamente RabbitMQ:

```powershell
cd rabbitmq
docker compose up -d
docker exec banco-cloud-rabbitmq-1 rabbitmqctl cluster_status
docker exec banco-cloud-rabbitmq-2 rabbitmqctl cluster_status
```

En la salida deben aparecer los nodos `rabbit@rabbitmq1` y `rabbit@rabbitmq2`.

## Pruebas
Con Usuarios iniciado y un JWT válido:

- `POST http://localhost:8081/api/rabbit-test/topic` publica por exchange Topic.
- `POST http://localhost:8081/api/rabbit-test/error` envía un mensaje de prueba a DLQ.
- `POST http://localhost:8081/api/rabbit-test/reintento` demuestra reintentos.

Los endpoints de los microservicios ahora requieren JWT. En Postman agrega `Authorization: Bearer <access_token>`.
