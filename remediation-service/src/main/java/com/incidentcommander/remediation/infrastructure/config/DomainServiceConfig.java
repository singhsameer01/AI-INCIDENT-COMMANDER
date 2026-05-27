package com.incidentcommander.remediation.infrastructure.config;

import com.incidentcommander.remediation.domain.service.ApprovalWorkflowService;
import com.incidentcommander.remediation.domain.service.DualApprovalValidator;
import com.incidentcommander.remediation.domain.service.RemediationCategoryResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainServiceConfig {

    @Value("${remediation.approval.expiry-minutes:30}")
    private int approvalExpiryMinutes;

    @Bean
    public RemediationCategoryResolver remediationCategoryResolver() {
        return new RemediationCategoryResolver();
    }

    @Bean
    public ApprovalWorkflowService approvalWorkflowService() {
        return new ApprovalWorkflowService(approvalExpiryMinutes);
    }

    @Bean
    public DualApprovalValidator dualApprovalValidator() {
        return new DualApprovalValidator();
    }
}
