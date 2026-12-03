package com.helpdesk.tracker.service;

import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.TicketCategory;
import com.helpdesk.tracker.domain.Urgency;

public record NewTicket(
        String title,
        String description,
        TicketCategory category,
        Impact impact,
        Urgency urgency,
        String requester,
        String assignee
) {
}
