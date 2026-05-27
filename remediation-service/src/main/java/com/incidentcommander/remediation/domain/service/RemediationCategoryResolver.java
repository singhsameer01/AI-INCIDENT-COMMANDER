package com.incidentcommander.remediation.domain.service;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ActionType;

public class RemediationCategoryResolver {

    public ActionCategory resolve(ActionType actionType) {
        return actionType.getCategory();
    }
}
