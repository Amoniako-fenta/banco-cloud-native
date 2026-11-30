package banco_cloud_usuarios.kafka.event;

import java.time.Instant;

public record UsuarioKafkaEvent(
        Long usuarioId,
        String email,
        String tipoEvento,
        Instant timestamp
) {}