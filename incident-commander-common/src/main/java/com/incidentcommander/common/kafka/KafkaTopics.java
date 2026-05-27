package com.incidentcommander.common.kafka;

public final class KafkaTopics {

    private KafkaTopics() {}

    public static final String LOGS_RAW = "logs.raw";
    public static final String TRACES_RAW = "traces.raw";
    public static final String METRICS_RAW = "metrics.raw";
    public static final String DEPLOYMENTS_EVENTS = "deployments.events";
    public static final String KUBERNETES_EVENTS = "kubernetes.events";
    public static final String INCIDENTS_DETECTED = "incidents.detected";
    public static final String INCIDENTS_ENRICHED = "incidents.enriched";
    public static final String AI_ANALYSIS_REQUEST = "ai.analysis.request";
    public static final String AI_ANALYSIS_RESPONSE = "ai.analysis.response";
    public static final String REMEDIATION_REQUEST = "remediation.request";
    public static final String REMEDIATION_APPROVED = "remediation.approved";
    public static final String REMEDIATION_EXECUTED = "remediation.executed";
    public static final String NOTIFICATIONS_EVENTS = "notifications.events";
    public static final String AUDIT_EVENTS = "audit.events";
    public static final String DLQ_SUFFIX = ".DLQ";

    public static String dlq(String topic) {
        return topic + DLQ_SUFFIX;
    }
}
