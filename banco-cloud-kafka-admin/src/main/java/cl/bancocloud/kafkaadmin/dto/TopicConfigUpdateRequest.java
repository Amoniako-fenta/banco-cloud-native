package cl.bancocloud.kafkaadmin.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

public record TopicConfigUpdateRequest(
        @NotEmpty Map<String, String> configs
) {}