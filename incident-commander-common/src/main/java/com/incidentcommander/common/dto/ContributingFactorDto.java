package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.ContributingFactorType;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ContributingFactorDto(
        String factor,
        String service,
        Double weight,
        String evidence,
        ContributingFactorType type
) {}
