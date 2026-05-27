package com.incidentcommander.common.enums;

public enum ActionType {

    RESTART_POD,
    SCALE_DEPLOYMENT,
    PAUSE_KAFKA_CONSUMER,
    CLEAR_CACHE,
    ROLLBACK_DEPLOYMENT,
    REROUTE_TRAFFIC,
    DB_FAILOVER,
    MASS_RESTART,
    NETWORK_PARTITION_RECOVERY,
    RESTART_SERVICE,
    TRIGGER_ALERT;

    public ActionCategory getCategory() {
        return switch (this) {
            case RESTART_POD,
                 SCALE_DEPLOYMENT,
                 PAUSE_KAFKA_CONSUMER,
                 CLEAR_CACHE,
                 RESTART_SERVICE,
                 TRIGGER_ALERT -> ActionCategory.SAFE;
            case ROLLBACK_DEPLOYMENT,
                 REROUTE_TRAFFIC -> ActionCategory.RESTRICTED;
            case DB_FAILOVER,
                 MASS_RESTART,
                 NETWORK_PARTITION_RECOVERY -> ActionCategory.DANGEROUS;
        };
    }
}
