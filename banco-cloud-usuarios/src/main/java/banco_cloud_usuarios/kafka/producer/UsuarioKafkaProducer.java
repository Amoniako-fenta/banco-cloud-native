package banco_cloud_usuarios.kafka.producer;

import banco_cloud_usuarios.kafka.event.UsuarioKafkaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class UsuarioKafkaProducer {

    private static final Logger log =
            LoggerFactory.getLogger(UsuarioKafkaProducer.class);

    private final KafkaTemplate<String, UsuarioKafkaEvent> kafkaTemplate;
    private final String usuariosTopic;

    public UsuarioKafkaProducer(
            KafkaTemplate<String, UsuarioKafkaEvent> kafkaTemplate,
            @Value("${app.kafka.topic.usuarios}") String usuariosTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.usuariosTopic = usuariosTopic;
    }

    public void enviarEvento(UsuarioKafkaEvent event) {
        kafkaTemplate.send(
                usuariosTopic,
                String.valueOf(event.usuarioId()),
                event
        );
        log.info("Evento Kafka enviado al topic {}: {}", usuariosTopic, event);
    }
}
