package banco_cloud_usuarios.controller;

import banco_cloud_usuarios.kafka.event.UsuarioKafkaEvent;
import banco_cloud_usuarios.kafka.producer.UsuarioKafkaProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/kafka/usuarios")
public class KafkaUsuarioTestController {

    private final UsuarioKafkaProducer producer;

    public KafkaUsuarioTestController(UsuarioKafkaProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/test")
    public ResponseEntity<String> enviarPrueba(@RequestBody UsuarioKafkaEvent request) {
        UsuarioKafkaEvent event = new UsuarioKafkaEvent(
                request.usuarioId(),
                request.email(),
                request.tipoEvento(),
                request.timestamp() != null ? request.timestamp() : Instant.now()
        );
        producer.enviarEvento(event);
        return ResponseEntity.ok("Evento publicado en Kafka: " + event);
    }
}