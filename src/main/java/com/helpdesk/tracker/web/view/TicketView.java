package com.helpdesk.tracker.web.view;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.SlaPolicy;
import com.helpdesk.tracker.domain.SlaStatus;
import com.helpdesk.tracker.domain.TicketCategory;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.domain.TicketWorkflow;
import com.helpdesk.tracker.domain.TriageMatrix;
import com.helpdesk.tracker.domain.Urgency;
import com.helpdesk.tracker.model.Ticket;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record TicketView(
        long id,
        String number,
        String title,
        String description,
        TicketCategory category,
        Impact impact,
        Urgency urgency,
        Priority priority,
        String triageReason,
        TicketStatus status,
        String requester,
        String assignee,
        String statusNote,
        Instant createdAt,
        Instant updatedAt,
        Instant resolvedAt,
        Instant closedAt,
        Instant dueAt,
        SlaStatus slaStatus,
        String timeLabel,
        List<TicketStatus> allowedTransitions,
        List<DefectLink> defects
) {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    public record DefectLink(long id, String number, String title) {
    }

    public static TicketView of(Ticket ticket, List<DefectLink> defects, Instant now) {
        SlaStatus sla = SlaPolicy.evaluate(ticket.getCreatedAt(), ticket.getDueAt(), ticket.getResolvedAt(), now);
        return new TicketView(
                ticket.getId(),
                ticket.getNumber(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getImpact(),
                ticket.getUrgency(),
                ticket.getPriority(),
                TriageMatrix.explain(ticket.getImpact(), ticket.getUrgency()),
                ticket.getStatus(),
                ticket.getRequester(),
                ticket.getAssignee(),
                ticket.getStatusNote(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getResolvedAt(),
                ticket.getClosedAt(),
                ticket.getDueAt(),
                sla,
                timeLabel(ticket, sla, now),
                TicketWorkflow.allowedTargets(ticket.getStatus()),
                defects
        );
    }

    private static String timeLabel(Ticket ticket, SlaStatus sla, Instant now) {
        if (ticket.getResolvedAt() != null) {
            return "Resolved in " + human(Duration.between(ticket.getCreatedAt(), ticket.getResolvedAt()));
        }
        if (sla == SlaStatus.BREACHED) {
            return "Overdue by " + human(Duration.between(ticket.getDueAt(), now));
        }
        return human(Duration.between(now, ticket.getDueAt())) + " left";
    }

    @JsonIgnore
    public String actionLabel(TicketStatus target) {
        if (target == TicketStatus.IN_PROGRESS && (status == TicketStatus.RESOLVED || status == TicketStatus.CLOSED)) {
            return "Reopen";
        }
        if (target == TicketStatus.IN_PROGRESS && status == TicketStatus.WAITING) {
            return "Resume work";
        }
        return target.actionLabel();
    }

    @JsonIgnore
    public String assigneeLabel() {
        return assignee == null || assignee.isBlank() ? "Unassigned" : assignee;
    }

    @JsonIgnore
    public String createdLabel() {
        return FORMAT.format(createdAt);
    }

    @JsonIgnore
    public String dueLabel() {
        return FORMAT.format(dueAt);
    }

    @JsonIgnore
    public String resolvedLabel() {
        return resolvedAt == null ? "—" : FORMAT.format(resolvedAt);
    }

    public static String human(Duration duration) {
        long minutes = Math.max(0, duration.toMinutes());
        long hours = minutes / 60;
        long mins = minutes % 60;
        if (hours >= 48) {
            long days = hours / 24;
            long remHours = hours % 24;
            return remHours == 0 ? days + "d" : days + "d " + remHours + "h";
        }
        if (hours > 0) {
            return mins == 0 ? hours + "h" : hours + "h " + mins + "m";
        }
        return mins + "m";
    }
}
