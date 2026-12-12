package banco_cloud_cajeros.config;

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

    @Value("${app.kafka.topic.cajeros}")
    private String cajerosTopic;

    @Value("${app.kafka.topic.cajeros-dlt}")
    private String cajerosDltTopic;

    @Bean
    public NewTopic cajerosEventosTopic() {
        return TopicBuilder.name(cajerosTopic)
                .partitions(3)
                .replicas(3)
                .config("retention.ms", "259200000") // 3 días
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic cajerosEventosDltTopic() {
        return TopicBuilder.name(cajerosDltTopic)
                .partitions(3)
                .replicas(3)
                .config("retention.ms", "604800000") // 7 días
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                template,
                (record, ex) -> {
                    log.error("[KAFKA-DLT] Cajero fallido enviado a DLT. topic={}, partition={}, offset={}, key={}, error={}",
                            record.topic(), record.partition(), record.offset(), record.key(), ex.getMessage());
                    return new TopicPartition(cajerosDltTopic, record.partition());
                }
        );

        FixedBackOff backOff = new FixedBackOff(2000L, 3L);
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        errorHandler.setRetryListeners((record, ex, deliveryAttempt) ->
                log.warn("[KAFKA-RETRY] Intento {} fallido para cajero topic={}, partition={}, offset={}, motivo={}",
                        deliveryAttempt, record.topic(), record.partition(), record.offset(), ex.getMessage())
        );

        return errorHandler;
    }
}