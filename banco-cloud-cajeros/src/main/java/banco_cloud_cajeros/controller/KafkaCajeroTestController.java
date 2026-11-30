package banco_cloud_cajeros.controller;

import banco_cloud_cajeros.kafka.event.CajeroKafkaEvent;
import banco_cloud_cajeros.kafka.producer.CajeroKafkaProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/kafka/cajeros")
public class KafkaCajeroTestController {

    private final CajeroKafkaProducer producer;

    public KafkaCajeroTestController(CajeroKafkaProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/test")
    public ResponseEntity<String> enviarPrueba(@RequestBody CajeroKafkaEvent request) {
        CajeroKafkaEvent event = new CajeroKafkaEvent(
                request.cajeroId(),
                request.ubicacion(),
                request.estado(),
                request.tipoEvento(),
                request.timestamp() != null ? request.timestamp() : Instant.now()
        );
        producer.enviarEvento(event);
        return ResponseEntity.ok("Evento de cajero publicado en Kafka: " + event);
    }
}