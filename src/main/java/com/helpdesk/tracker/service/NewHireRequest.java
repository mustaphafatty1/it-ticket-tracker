package com.helpdesk.tracker.service;

import java.time.LocalDate;

public record NewHireRequest(
        String name,
        String roleTitle,
        String department,
        LocalDate startDate,
        String manager
) {
}
