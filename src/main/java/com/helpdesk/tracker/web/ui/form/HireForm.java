package com.helpdesk.tracker.web.ui.form;

import com.helpdesk.tracker.service.NewHireRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class HireForm {

    @NotBlank(message = "Enter the hire's name")
    @Size(max = 80)
    private String name = "";

    @NotBlank(message = "Enter the role")
    @Size(max = 80)
    private String roleTitle = "";

    @NotBlank(message = "Enter the department")
    @Size(max = 80)
    private String department = "";

    @NotNull(message = "Enter the start date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotBlank(message = "Enter the manager")
    @Size(max = 80)
    private String manager = "";

    public NewHireRequest toCommand() {
        return new NewHireRequest(name, roleTitle, department, startDate, manager);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRoleTitle() {
        return roleTitle;
    }

    public void setRoleTitle(String roleTitle) {
        this.roleTitle = roleTitle;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }
}
