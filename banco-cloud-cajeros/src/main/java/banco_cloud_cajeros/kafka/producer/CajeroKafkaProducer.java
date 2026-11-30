package banco_cloud_cajeros.kafka.producer;

import banco_cloud_cajeros.kafka.event.CajeroKafkaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CajeroKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(CajeroKafkaProducer.class);

    private final KafkaTemplate<String, CajeroKafkaEvent> kafkaTemplate;
    private final String topic;

    public CajeroKafkaProducer(
            KafkaTemplate<String, CajeroKafkaEvent> kafkaTemplate,
            @Value("${app.kafka.topic.cajeros}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void enviarEvento(CajeroKafkaEvent event) {
        String key = event.cajeroId() != null ? String.valueOf(event.cajeroId()) : "sin-id";

        kafkaTemplate.send(topic, key, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("[KAFKA-PRODUCER] Error enviando evento de cajero key={}: {}", key, ex.getMessage(), ex);
            } else {
                log.info("[KAFKA-PRODUCER] Evento cajero enviado -> topic={}, partition={}, offset={}, key={}, tipo={}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        key,
                        event.tipoEvento());
            }
        });
    }
}