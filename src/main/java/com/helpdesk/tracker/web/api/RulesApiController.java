package com.helpdesk.tracker.web.api;

import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.SlaPolicy;
import com.helpdesk.tracker.domain.TicketWorkflow;
import com.helpdesk.tracker.domain.TriageMatrix;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rules")
public class RulesApiController {

    @GetMapping
    public Map<String, Object> rules() {
        Map<String, Integer> targets = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            targets.put(priority.name(), priority.getResolutionHours());
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("priorityMatrix", TriageMatrix.cells());
        body.put("resolutionTargetsHours", targets);
        body.put("atRiskPercent", SlaPolicy.AT_RISK_PERCENT);
        body.put("clock", "Resolution targets are clock hours from ticket creation. Re-triage keeps the original open time and moves the due instant.");
        body.put("slaOutcomes", Map.of(
                "met", "Resolved on or before the due instant.",
                "breached", "Resolved after the due instant, or still open at the due instant.",
                "atRisk", "Still open and at least " + SlaPolicy.AT_RISK_PERCENT + "% of the target has elapsed.",
                "compliance", "Met tickets divided by tickets that are resolved, closed, or already breached. Open tickets still inside the window are excluded.",
                "meanTimeToResolve", "Average clock hours from open to resolved."
        ));
        body.put("ticketWorkflow", TicketWorkflow.transitions());
        return body;
    }
}
