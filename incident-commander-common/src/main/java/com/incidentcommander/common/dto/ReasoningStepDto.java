package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReasoningStepDto(
        Integer step,
        String observation,
        String reasoning,
        String conclusion
) {}
