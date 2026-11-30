package cl.bancocloud.kafkaadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record TopicRequest(
        @NotBlank String name,
        @Min(1) int partitions,
        @Min(1) short replicationFactor,
        Map<String, String> configs
) {}