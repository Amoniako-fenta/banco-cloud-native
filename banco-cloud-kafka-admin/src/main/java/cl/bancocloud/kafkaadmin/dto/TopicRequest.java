package cl.bancocloud.kafkaadmin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.Map;

public record TopicRequest(
        @NotBlank @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Nombre de tópico inválido") String name,
        @Min(1) @Max(24) int partitions,
        @Min(1) @Max(3) short replicationFactor,
        Map<String, String> configs
) {}