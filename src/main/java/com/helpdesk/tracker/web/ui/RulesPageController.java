package com.helpdesk.tracker.web.ui;

import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.SlaPolicy;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.domain.TicketWorkflow;
import com.helpdesk.tracker.domain.TriageMatrix;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RulesPageController {

    public record Flow(TicketStatus from, List<TicketStatus> to) {
    }

    @GetMapping("/rules")
    public String rules(Model model) {
        List<Flow> flows = new ArrayList<>();
        for (TicketStatus status : TicketStatus.values()) {
            flows.add(new Flow(status, TicketWorkflow.allowedTargets(status)));
        }
        model.addAttribute("matrix", TriageMatrix.rows());
        model.addAttribute("targets", Priority.values());
        model.addAttribute("atRiskPercent", SlaPolicy.AT_RISK_PERCENT);
        model.addAttribute("flows", flows);
        return "rules";
    }
}
