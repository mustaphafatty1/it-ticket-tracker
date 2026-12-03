package com.helpdesk.tracker.web.api.dto;

import com.helpdesk.tracker.domain.TicketStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusChangeRequest(
        @NotNull TicketStatus status,
        @Size(max = 500) String note
) {
}
