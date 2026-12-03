package com.helpdesk.tracker.web.api.dto;

import jakarta.validation.constraints.Size;

public record AssignmentRequest(
        @Size(max = 80) String assignee
) {
}
