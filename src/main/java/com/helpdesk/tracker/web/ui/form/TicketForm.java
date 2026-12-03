package com.helpdesk.tracker.web.ui.form;

import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.TicketCategory;
import com.helpdesk.tracker.domain.Urgency;
import com.helpdesk.tracker.service.NewTicket;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TicketForm {

    @NotBlank(message = "Enter a title")
    @Size(max = 140)
    private String title = "";

    @NotBlank(message = "Enter a description")
    @Size(max = 4000)
    private String description = "";

    @NotNull(message = "Choose a category")
    private TicketCategory category = TicketCategory.SOFTWARE;

    @NotNull(message = "Choose an impact")
    private Impact impact = Impact.MEDIUM;

    @NotNull(message = "Choose an urgency")
    private Urgency urgency = Urgency.MEDIUM;

    @NotBlank(message = "Enter the requester")
    @Size(max = 80)
    private String requester = "";

    @Size(max = 80)
    private String assignee = "";

    public NewTicket toCommand() {
        return new NewTicket(title, description, category, impact, urgency, requester, assignee);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public void setCategory(TicketCategory category) {
        this.category = category;
    }

    public Impact getImpact() {
        return impact;
    }

    public void setImpact(Impact impact) {
        this.impact = impact;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public void setUrgency(Urgency urgency) {
        this.urgency = urgency;
    }

    public String getRequester() {
        return requester;
    }

    public void setRequester(String requester) {
        this.requester = requester;
    }

    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }
}
