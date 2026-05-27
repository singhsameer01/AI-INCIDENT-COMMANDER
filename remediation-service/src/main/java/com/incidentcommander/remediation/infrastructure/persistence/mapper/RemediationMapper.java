package com.incidentcommander.remediation.infrastructure.persistence.mapper;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ActionType;
import com.incidentcommander.common.enums.ApprovalStatus;
import com.incidentcommander.common.enums.RemediationStatus;
import com.incidentcommander.remediation.domain.model.ApprovalRequest;
import com.incidentcommander.remediation.domain.model.RemediationAction;
import com.incidentcommander.remediation.infrastructure.persistence.entity.ApprovalRequestEntity;
import com.incidentcommander.remediation.infrastructure.persistence.entity.RemediationActionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring")
public abstract class RemediationMapper {

    // RemediationAction <-> RemediationActionEntity

    @Mapping(target = "id", source = "id", qualifiedByName = "stringToUuid")
    @Mapping(target = "actionType", source = "actionType", qualifiedByName = "actionTypeToString")
    @Mapping(target = "category", source = "category", qualifiedByName = "categoryToString")
    @Mapping(target = "status", source = "status", qualifiedByName = "remediationStatusToString")
    public abstract RemediationActionEntity toEntity(RemediationAction domain);

    @Mapping(target = "id", source = "id", qualifiedByName = "uuidToString")
    @Mapping(target = "actionType", source = "actionType", qualifiedByName = "stringToActionType")
    @Mapping(target = "category", source = "category", qualifiedByName = "stringToCategory")
    @Mapping(target = "status", source = "status", qualifiedByName = "stringToRemediationStatus")
    public abstract RemediationAction toDomain(RemediationActionEntity entity);

    // ApprovalRequest <-> ApprovalRequestEntity

    @Mapping(target = "id", source = "id", qualifiedByName = "stringToUuid")
    @Mapping(target = "status", source = "status", qualifiedByName = "approvalStatusToString")
    public abstract ApprovalRequestEntity toEntity(ApprovalRequest domain);

    @Mapping(target = "id", source = "id", qualifiedByName = "uuidToString")
    @Mapping(target = "status", source = "status", qualifiedByName = "stringToApprovalStatus")
    public abstract ApprovalRequest toDomain(ApprovalRequestEntity entity);

    // Named conversion methods

    @Named("stringToUuid")
    public UUID stringToUuid(String id) {
        if (id == null) return null;
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return UUID.randomUUID();
        }
    }

    @Named("uuidToString")
    public String uuidToString(UUID id) {
        return id != null ? id.toString() : null;
    }

    @Named("actionTypeToString")
    public String actionTypeToString(ActionType actionType) {
        return actionType != null ? actionType.name() : null;
    }

    @Named("stringToActionType")
    public ActionType stringToActionType(String actionType) {
        return actionType != null ? ActionType.valueOf(actionType) : null;
    }

    @Named("categoryToString")
    public String categoryToString(ActionCategory category) {
        return category != null ? category.name() : null;
    }

    @Named("stringToCategory")
    public ActionCategory stringToCategory(String category) {
        return category != null ? ActionCategory.valueOf(category) : null;
    }

    @Named("remediationStatusToString")
    public String remediationStatusToString(RemediationStatus status) {
        return status != null ? status.name() : null;
    }

    @Named("stringToRemediationStatus")
    public RemediationStatus stringToRemediationStatus(String status) {
        return status != null ? RemediationStatus.valueOf(status) : null;
    }

    @Named("approvalStatusToString")
    public String approvalStatusToString(ApprovalStatus status) {
        return status != null ? status.name() : null;
    }

    @Named("stringToApprovalStatus")
    public ApprovalStatus stringToApprovalStatus(String status) {
        return status != null ? ApprovalStatus.valueOf(status) : null;
    }
}
