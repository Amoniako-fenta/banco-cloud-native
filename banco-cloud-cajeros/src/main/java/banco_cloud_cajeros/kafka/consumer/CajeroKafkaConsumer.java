package banco_cloud_cajeros.kafka.consumer;

import banco_cloud_cajeros.kafka.event.CajeroKafkaEvent;
import banco_cloud_cajeros.service.CajeroEventoProcesadorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class CajeroKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(CajeroKafkaConsumer.class);

    private final CajeroEventoProcesadorService procesadorService;

    public CajeroKafkaConsumer(CajeroEventoProcesadorService procesadorService) {
        this.procesadorService = procesadorService;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.cajeros}",
            groupId = "cajeros-consumer-group",
            concurrency = "2"
    )
    public void consumirEventoCajero(
            @Payload CajeroKafkaEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("[KAFKA-CONSUMER][cajeros-consumer-group] Recibido topic={}, partition={}, offset={}, payload={}",
                topic, partition, offset, event);
        procesadorService.procesarEventoCajero(event);
    }
}