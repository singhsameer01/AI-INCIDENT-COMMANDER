package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDto(
        String type,
        String title,
        int status,
        String detail,
        String instance,
        Instant timestamp
) {}
