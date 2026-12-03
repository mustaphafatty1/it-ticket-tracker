package com.helpdesk.tracker.web.ui.form;

import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RootCauseCategory;
import com.helpdesk.tracker.service.NewDefect;
import com.helpdesk.tracker.web.view.DefectView;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DefectForm {

    @NotBlank(message = "Enter a title")
    @Size(max = 140)
    private String title = "";

    @NotBlank(message = "Enter what was found")
    @Size(max = 4000)
    private String description = "";

    private Long ticketId;

    @NotNull(message = "Choose a severity")
    private Priority severity = Priority.P3;

    @NotNull(message = "Choose a root-cause category")
    private RootCauseCategory rootCause = RootCauseCategory.PROCESS;

    @Size(max = 500)
    private String why1 = "";

    @Size(max = 500)
    private String why2 = "";

    @Size(max = 500)
    private String why3 = "";

    @Size(max = 500)
    private String why4 = "";

    @Size(max = 500)
    private String why5 = "";

    @Size(max = 2000)
    private String correctiveAction = "";

    public static DefectForm from(DefectView defect) {
        DefectForm form = new DefectForm();
        form.setTitle(defect.title());
        form.setDescription(defect.description());
        form.setTicketId(defect.ticketId());
        form.setSeverity(defect.severity());
        form.setRootCause(defect.rootCause());
        form.setWhy1(nullToEmpty(defect.why1()));
        form.setWhy2(nullToEmpty(defect.why2()));
        form.setWhy3(nullToEmpty(defect.why3()));
        form.setWhy4(nullToEmpty(defect.why4()));
        form.setWhy5(nullToEmpty(defect.why5()));
        form.setCorrectiveAction(nullToEmpty(defect.correctiveAction()));
        return form;
    }

    public NewDefect toCommand() {
        return new NewDefect(title, description, ticketId, severity, rootCause, why1, why2, why3, why4, why5, correctiveAction);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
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

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public Priority getSeverity() {
        return severity;
    }

    public void setSeverity(Priority severity) {
        this.severity = severity;
    }

    public RootCauseCategory getRootCause() {
        return rootCause;
    }

    public void setRootCause(RootCauseCategory rootCause) {
        this.rootCause = rootCause;
    }

    public String getWhy1() {
        return why1;
    }

    public void setWhy1(String why1) {
        this.why1 = why1;
    }

    public String getWhy2() {
        return why2;
    }

    public void setWhy2(String why2) {
        this.why2 = why2;
    }

    public String getWhy3() {
        return why3;
    }

    public void setWhy3(String why3) {
        this.why3 = why3;
    }

    public String getWhy4() {
        return why4;
    }

    public void setWhy4(String why4) {
        this.why4 = why4;
    }

    public String getWhy5() {
        return why5;
    }

    public void setWhy5(String why5) {
        this.why5 = why5;
    }

    public String getCorrectiveAction() {
        return correctiveAction;
    }

    public void setCorrectiveAction(String correctiveAction) {
        this.correctiveAction = correctiveAction;
    }
}
