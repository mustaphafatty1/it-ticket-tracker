package com.helpdesk.tracker.web.api.dto;

import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.TicketCategory;
import com.helpdesk.tracker.domain.Urgency;
import com.helpdesk.tracker.service.NewTicket;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank @Size(max = 140) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotNull TicketCategory category,
        @NotNull Impact impact,
        @NotNull Urgency urgency,
        @NotBlank @Size(max = 80) String requester,
        @Size(max = 80) String assignee
) {
    public NewTicket toCommand() {
        return new NewTicket(title, description, category, impact, urgency, requester, assignee);
    }
}
