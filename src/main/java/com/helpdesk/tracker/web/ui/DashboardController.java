package com.helpdesk.tracker.web.ui;

import com.helpdesk.tracker.domain.SlaStatus;
import com.helpdesk.tracker.service.MetricsService;
import com.helpdesk.tracker.service.OnboardingService;
import com.helpdesk.tracker.service.TicketService;
import com.helpdesk.tracker.web.view.TicketView;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final MetricsService metrics;
    private final TicketService tickets;
    private final OnboardingService onboarding;

    public DashboardController(MetricsService metrics, TicketService tickets, OnboardingService onboarding) {
        this.metrics = metrics;
        this.tickets = tickets;
        this.onboarding = onboarding;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        List<TicketView> attention = tickets.list(null, null).stream()
                .filter(ticket -> ticket.status().isOpen())
                .filter(ticket -> ticket.slaStatus() == SlaStatus.BREACHED || ticket.slaStatus() == SlaStatus.AT_RISK)
                .sorted((left, right) -> {
                    int bySla = rank(left.slaStatus()) - rank(right.slaStatus());
                    if (bySla != 0) {
                        return bySla;
                    }
                    return left.priority().compareTo(right.priority());
                })
                .toList();
        model.addAttribute("metrics", metrics.snapshot());
        model.addAttribute("attention", attention);
        model.addAttribute("hires", onboarding.list());
        return "dashboard";
    }

    private static int rank(SlaStatus status) {
        return switch (status) {
            case BREACHED -> 0;
            case AT_RISK -> 1;
            case ON_TRACK -> 2;
            case MET -> 3;
        };
    }
}
