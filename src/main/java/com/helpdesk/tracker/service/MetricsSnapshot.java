package com.helpdesk.tracker.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RootCauseCategory;
import java.util.List;
import java.util.Map;

public record MetricsSnapshot(
        Map<Priority, Long> openByPriority,
        long openTickets,
        long atRiskTickets,
        long breachedTickets,
        Double slaCompliancePercent,
        long slaSampleSize,
        long slaMetCount,
        Double meanTimeToResolveHours,
        long resolvedTicketCount,
        List<RootCauseTotal> topRootCauses,
        long openDefects,
        long hiresInProgress
) {
    public record RootCauseTotal(RootCauseCategory rootCause, long count) {
    }

    @JsonProperty("complianceLabel")
    public String complianceLabel() {
        if (slaCompliancePercent == null) {
            return "n/a";
        }
        return slaCompliancePercent + "%";
    }

    @JsonProperty("mttrLabel")
    public String mttrLabel() {
        if (meanTimeToResolveHours == null) {
            return "n/a";
        }
        return meanTimeToResolveHours + " h";
    }
}
