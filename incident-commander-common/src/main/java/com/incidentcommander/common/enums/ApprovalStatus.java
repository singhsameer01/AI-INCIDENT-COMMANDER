package com.incidentcommander.common.enums;

public enum ApprovalStatus {
    PENDING,
    APPROVED,
    REJECTED,
    EXPIRED,
    EXECUTED,
    ROLLED_BACK;

    public boolean isTerminal() {
        return switch (this) {
            case APPROVED, REJECTED, EXPIRED -> true;
            default -> false;
        };
    }
}
