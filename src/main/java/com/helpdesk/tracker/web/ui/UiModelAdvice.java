package com.helpdesk.tracker.web.ui;

import com.helpdesk.tracker.domain.DefectStatus;
import com.helpdesk.tracker.domain.DemoDirectory;
import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RootCauseCategory;
import com.helpdesk.tracker.domain.TicketCategory;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.domain.Urgency;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.helpdesk.tracker.web.ui")
public class UiModelAdvice {

    @ModelAttribute("nav")
    public String nav(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.startsWith("/tickets")) {
            return "tickets";
        }
        if (path.startsWith("/onboarding")) {
            return "onboarding";
        }
        if (path.startsWith("/quality")) {
            return "quality";
        }
        if (path.startsWith("/rules")) {
            return "rules";
        }
        return "home";
    }

    @ModelAttribute("categories")
    public TicketCategory[] categories() {
        return TicketCategory.values();
    }

    @ModelAttribute("impacts")
    public Impact[] impacts() {
        return Impact.values();
    }

    @ModelAttribute("urgencies")
    public Urgency[] urgencies() {
        return Urgency.values();
    }

    @ModelAttribute("priorities")
    public Priority[] priorities() {
        return Priority.values();
    }

    @ModelAttribute("ticketStatuses")
    public TicketStatus[] ticketStatuses() {
        return TicketStatus.values();
    }

    @ModelAttribute("rootCauses")
    public RootCauseCategory[] rootCauses() {
        return RootCauseCategory.values();
    }

    @ModelAttribute("defectStatuses")
    public DefectStatus[] defectStatuses() {
        return DefectStatus.values();
    }

    @ModelAttribute("technicians")
    public java.util.List<String> technicians() {
        return DemoDirectory.TECHNICIANS;
    }
}
