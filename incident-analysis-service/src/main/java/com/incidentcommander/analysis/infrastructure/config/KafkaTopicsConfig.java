package com.incidentcommander.analysis.infrastructure.config;

import com.incidentcommander.common.kafka.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    @Bean public NewTopic logsRawTopic() { return TopicBuilder.name(KafkaTopics.LOGS_RAW).partitions(6).replicas(1).build(); }
    @Bean public NewTopic logsRawDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.LOGS_RAW)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic metricsRawTopic() { return TopicBuilder.name(KafkaTopics.METRICS_RAW).partitions(6).replicas(1).build(); }
    @Bean public NewTopic metricsRawDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.METRICS_RAW)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic tracesRawTopic() { return TopicBuilder.name(KafkaTopics.TRACES_RAW).partitions(6).replicas(1).build(); }
    @Bean public NewTopic tracesRawDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.TRACES_RAW)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic deploymentsEventsTopic() { return TopicBuilder.name(KafkaTopics.DEPLOYMENTS_EVENTS).partitions(3).replicas(1).build(); }
    @Bean public NewTopic deploymentsEventsDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.DEPLOYMENTS_EVENTS)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic kubernetesEventsTopic() { return TopicBuilder.name(KafkaTopics.KUBERNETES_EVENTS).partitions(3).replicas(1).build(); }
    @Bean public NewTopic kubernetesEventsDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.KUBERNETES_EVENTS)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic incidentsDetectedTopic() { return TopicBuilder.name(KafkaTopics.INCIDENTS_DETECTED).partitions(3).replicas(1).build(); }
    @Bean public NewTopic incidentsDetectedDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.INCIDENTS_DETECTED)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic incidentsEnrichedTopic() { return TopicBuilder.name(KafkaTopics.INCIDENTS_ENRICHED).partitions(3).replicas(1).build(); }
    @Bean public NewTopic incidentsEnrichedDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.INCIDENTS_ENRICHED)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic aiAnalysisRequestTopic() { return TopicBuilder.name(KafkaTopics.AI_ANALYSIS_REQUEST).partitions(3).replicas(1).build(); }
    @Bean public NewTopic aiAnalysisRequestDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.AI_ANALYSIS_REQUEST)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic aiAnalysisResponseTopic() { return TopicBuilder.name(KafkaTopics.AI_ANALYSIS_RESPONSE).partitions(3).replicas(1).build(); }
    @Bean public NewTopic aiAnalysisResponseDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.AI_ANALYSIS_RESPONSE)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic remediationRequestTopic() { return TopicBuilder.name(KafkaTopics.REMEDIATION_REQUEST).partitions(3).replicas(1).build(); }
    @Bean public NewTopic remediationRequestDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.REMEDIATION_REQUEST)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic remediationApprovedTopic() { return TopicBuilder.name(KafkaTopics.REMEDIATION_APPROVED).partitions(3).replicas(1).build(); }
    @Bean public NewTopic remediationApprovedDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.REMEDIATION_APPROVED)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic remediationExecutedTopic() { return TopicBuilder.name(KafkaTopics.REMEDIATION_EXECUTED).partitions(3).replicas(1).build(); }
    @Bean public NewTopic remediationExecutedDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.REMEDIATION_EXECUTED)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic auditEventsTopic() { return TopicBuilder.name(KafkaTopics.AUDIT_EVENTS).partitions(3).replicas(1).build(); }
    @Bean public NewTopic auditEventsDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.AUDIT_EVENTS)).partitions(1).replicas(1).build(); }

    @Bean public NewTopic notificationsEventsTopic() { return TopicBuilder.name(KafkaTopics.NOTIFICATIONS_EVENTS).partitions(3).replicas(1).build(); }
    @Bean public NewTopic notificationsEventsDlqTopic() { return TopicBuilder.name(KafkaTopics.dlq(KafkaTopics.NOTIFICATIONS_EVENTS)).partitions(1).replicas(1).build(); }
}
