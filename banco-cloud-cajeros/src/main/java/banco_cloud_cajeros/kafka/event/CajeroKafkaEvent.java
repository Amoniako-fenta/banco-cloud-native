package banco_cloud_cajeros.kafka.event;

import java.time.Instant;

public record CajeroKafkaEvent(
        Long cajeroId,
        String ubicacion,
        String estado,
        String tipoEvento,
        Instant timestamp
) {}