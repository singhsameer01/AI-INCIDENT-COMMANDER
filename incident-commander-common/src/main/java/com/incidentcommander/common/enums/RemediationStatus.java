package com.incidentcommander.common.enums;

public enum RemediationStatus {
    PENDING,
    PENDING_APPROVAL,
    APPROVED,
    REJECTED,
    EXECUTING,
    EXECUTED,
    FAILED,
    ROLLED_BACK;

    public boolean isTerminal() {
        return switch (this) {
            case EXECUTED, FAILED, ROLLED_BACK, REJECTED -> true;
            default -> false;
        };
    }
}
