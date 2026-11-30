package banco_cloud_usuarios.kafka.consumer;

import banco_cloud_usuarios.kafka.event.UsuarioKafkaEvent;
import banco_cloud_usuarios.service.UsuarioEventoProcesadorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class UsuarioKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(UsuarioKafkaConsumer.class);

    private final UsuarioEventoProcesadorService procesadorService;

    public UsuarioKafkaConsumer(UsuarioEventoProcesadorService procesadorService) {
        this.procesadorService = procesadorService;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.usuarios}",
            groupId = "usuarios-consumer-group",
            concurrency = "2"
    )
    public void consumirEventoUsuario(
            @Payload UsuarioKafkaEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("[KAFKA-CONSUMER][usuarios-consumer-group] Recibido topic={}, partition={}, offset={}, payload={}",
                topic, partition, offset, event);
        procesadorService.procesarEventoUsuario(event);
    }

    @KafkaListener(
            topics = "${app.kafka.topic.usuarios}",
            groupId = "usuarios-auditoria-group"
    )
    public void consumirAuditoriaUsuario(
            @Payload UsuarioKafkaEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("[KAFKA-CONSUMER][usuarios-auditoria-group] Recibido partition={}, offset={}", partition, offset);
        procesadorService.registrarAuditoria(event);
    }
}