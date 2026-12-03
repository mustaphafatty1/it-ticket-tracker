package com.helpdesk.tracker.web.api.dto;

import com.helpdesk.tracker.domain.DefectStatus;
import jakarta.validation.constraints.NotNull;

public record DefectStatusRequest(
        @NotNull DefectStatus status
) {
}
