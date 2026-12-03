package com.helpdesk.tracker.web.api.dto;

import com.helpdesk.tracker.service.NewHireRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateHireRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 80) String roleTitle,
        @NotBlank @Size(max = 80) String department,
        @NotNull LocalDate startDate,
        @NotBlank @Size(max = 80) String manager
) {
    public NewHireRequest toCommand() {
        return new NewHireRequest(name, roleTitle, department, startDate, manager);
    }
}
