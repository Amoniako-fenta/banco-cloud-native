package banco_cloud_usuarios.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@EnableKafka
@Configuration
public class KafkaConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConfig.class);

    @Value("${app.kafka.topic.usuarios}")
    private String usuariosTopic;

    @Value("${app.kafka.topic.usuarios-dlt}")
    private String usuariosDltTopic;

    @Bean
    public NewTopic usuariosEventosTopic() {
        return TopicBuilder.name(usuariosTopic)
                .partitions(3)
                .replicas(3)
                .config("retention.ms", "604800000") // 7 días
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic usuariosEventosDltTopic() {
        return TopicBuilder.name(usuariosDltTopic)
                .partitions(3)
                .replicas(3)
                .config("retention.ms", "1209600000") // 14 días
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                template,
                (record, ex) -> {
                    log.error("[KAFKA-DLT] Enviando mensaje a DLT. topic={}, partition={}, offset={}, key={}, error={}",
                            record.topic(), record.partition(), record.offset(), record.key(), ex.getMessage());
                    return new TopicPartition(usuariosDltTopic, record.partition());
                }
        );

        // 3 reintentos con 2 segundos entre cada uno
        FixedBackOff backOff = new FixedBackOff(2000L, 3L);
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        errorHandler.setRetryListeners((record, ex, deliveryAttempt) ->
                log.warn("[KAFKA-RETRY] Intento {} fallido para topic={}, partition={}, offset={}, key={}, motivo={}",
                        deliveryAttempt, record.topic(), record.partition(), record.offset(), record.key(), ex.getMessage())
        );

        return errorHandler;
    }
}