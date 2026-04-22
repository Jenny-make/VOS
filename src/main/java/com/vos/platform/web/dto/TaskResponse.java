package com.vos.platform.web.dto;

import com.vos.platform.common.enums.TaskStatus;

import java.util.List;

public record TaskResponse(
        Long taskId,
        String taskType,
        TaskStatus status,
        int totalCount,
        int successCount,
        int failCount,
        List<TaskDetailResponse> details
) {
    public record TaskDetailResponse(
            String businessKey,
            TaskStatus status,
            String failReason
    ) {
    }
}

