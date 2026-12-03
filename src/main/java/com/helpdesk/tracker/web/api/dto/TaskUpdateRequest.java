package com.helpdesk.tracker.web.api.dto;

import com.helpdesk.tracker.domain.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskUpdateRequest(
        @NotNull TaskStatus status
) {
}
