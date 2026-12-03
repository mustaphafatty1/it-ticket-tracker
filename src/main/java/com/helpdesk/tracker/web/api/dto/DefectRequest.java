package com.helpdesk.tracker.web.api.dto;

import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RootCauseCategory;
import com.helpdesk.tracker.service.NewDefect;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DefectRequest(
        @NotBlank @Size(max = 140) String title,
        @NotBlank @Size(max = 4000) String description,
        Long ticketId,
        @NotNull Priority severity,
        @NotNull RootCauseCategory rootCause,
        @Size(max = 500) String why1,
        @Size(max = 500) String why2,
        @Size(max = 500) String why3,
        @Size(max = 500) String why4,
        @Size(max = 500) String why5,
        @Size(max = 2000) String correctiveAction
) {
    public NewDefect toCommand() {
        return new NewDefect(title, description, ticketId, severity, rootCause, why1, why2, why3, why4, why5, correctiveAction);
    }
}
