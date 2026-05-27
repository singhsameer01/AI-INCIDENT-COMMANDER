package com.incidentcommander.remediation.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record ApprovalDecisionRequest(
        @NotBlank(message = "Approver ID must not be blank")
        String approverId,

        boolean approved,

        String comment
) {}
