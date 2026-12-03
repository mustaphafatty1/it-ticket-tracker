package com.helpdesk.tracker.web.api.dto;

import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.Urgency;
import jakarta.validation.constraints.NotNull;

public record TriageRequest(
        @NotNull Impact impact,
        @NotNull Urgency urgency
) {
}
