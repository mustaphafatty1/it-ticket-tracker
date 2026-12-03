package com.helpdesk.tracker.service;

import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RootCauseCategory;

public record NewDefect(
        String title,
        String description,
        Long ticketId,
        Priority severity,
        RootCauseCategory rootCause,
        String why1,
        String why2,
        String why3,
        String why4,
        String why5,
        String correctiveAction
) {
}
