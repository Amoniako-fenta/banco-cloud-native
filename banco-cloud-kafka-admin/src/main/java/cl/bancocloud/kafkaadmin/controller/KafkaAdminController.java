package cl.bancocloud.kafkaadmin.controller;

import cl.bancocloud.kafkaadmin.dto.TopicConfigUpdateRequest;
import cl.bancocloud.kafkaadmin.dto.TopicRequest;
import cl.bancocloud.kafkaadmin.service.KafkaAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/kafka")
public class KafkaAdminController {

    private final KafkaAdminService service;

    public KafkaAdminController(KafkaAdminService service) {
        this.service = service;
    }

    @PostMapping("/topics")
    public ResponseEntity<Map<String, String>> createTopic(@Valid @RequestBody TopicRequest request)
            throws ExecutionException, InterruptedException {
        service.createTopic(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Tópico creado correctamente", "topic", request.name()));
    }

    @GetMapping("/topics")
    public ResponseEntity<Set<String>> listTopics() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(service.listTopics());
    }

    @GetMapping("/topics/{name}")
    public ResponseEntity<Map<String, Object>> describeTopic(@PathVariable String name)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(service.describeTopic(name));
    }

    @PutMapping("/topics/{name}/config")
    public ResponseEntity<Map<String, String>> updateTopicConfig(
            @PathVariable String name,
            @Valid @RequestBody TopicConfigUpdateRequest request) throws ExecutionException, InterruptedException {
        service.updateTopicConfig(name, request.configs());
        return ResponseEntity.ok(Map.of("message", "Configuración actualizada", "topic", name));
    }

    @DeleteMapping("/topics/{name}")
    public ResponseEntity<Map<String, String>> deleteTopic(@PathVariable String name)
            throws ExecutionException, InterruptedException {
        service.deleteTopic(name);
        return ResponseEntity.ok(Map.of("message", "Tópico eliminado", "topic", name));
    }

    @GetMapping("/groups")
    public ResponseEntity<List<Map<String, Object>>> listGroups() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(service.listConsumerGroups());
    }

    @GetMapping("/groups/{groupId}")
    public ResponseEntity<Map<String, Object>> describeGroup(@PathVariable String groupId)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(service.describeConsumerGroup(groupId));
    }
}