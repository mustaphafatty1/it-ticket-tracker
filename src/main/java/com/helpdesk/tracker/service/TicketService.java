package com.helpdesk.tracker.service;

import com.helpdesk.tracker.domain.BusinessRuleException;
import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.NotFoundException;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.RecordNumbers;
import com.helpdesk.tracker.domain.SlaPolicy;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.domain.TicketWorkflow;
import com.helpdesk.tracker.domain.TriageMatrix;
import com.helpdesk.tracker.domain.Urgency;
import com.helpdesk.tracker.model.Ticket;
import com.helpdesk.tracker.repo.DefectRepository;
import com.helpdesk.tracker.repo.TicketRepository;
import com.helpdesk.tracker.web.view.TicketView;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TicketService {

    private final TicketRepository tickets;
    private final DefectRepository defects;
    private final Clock clock;

    public TicketService(TicketRepository tickets, DefectRepository defects, Clock clock) {
        this.tickets = tickets;
        this.defects = defects;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<TicketView> list(TicketStatus status, Priority priority) {
        Instant now = clock.instant();
        List<Ticket> found = find(status, priority);
        return found.stream()
                .map(ticket -> TicketView.of(ticket, List.of(), now))
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketView getView(long id) {
        Ticket ticket = get(id);
        List<TicketView.DefectLink> links = defects.findByTicketIdOrderByDetectedAtDesc(id).stream()
                .map(defect -> new TicketView.DefectLink(defect.getId(), defect.getNumber(), defect.getTitle()))
                .toList();
        return TicketView.of(ticket, links, clock.instant());
    }

    @Transactional(readOnly = true)
    public Ticket get(long id) {
        return tickets.findById(id).orElseThrow(() -> new NotFoundException("Ticket", id));
    }

    public Ticket create(NewTicket request) {
        Instant now = clock.instant();
        Ticket ticket = new Ticket();
        applyContent(ticket, request);
        ticket.setStatus(ticket.getAssignee() == null ? TicketStatus.NEW : TicketStatus.TRIAGED);
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);
        ticket.setDueAt(SlaPolicy.dueAt(now, ticket.getPriority()));
        ticket.setNumber(temporaryNumber());
        tickets.saveAndFlush(ticket);
        ticket.setNumber(RecordNumbers.ticket(ticket.getId()));
        return ticket;
    }

    public Ticket changeStatus(long id, TicketStatus to, String note) {
        Ticket ticket = get(id);
        TicketStatus from = ticket.getStatus();
        TicketWorkflow.requireChange(from, to);
        Instant now = clock.instant();
        ticket.setStatus(to);
        ticket.setUpdatedAt(now);
        String cleanedNote = Text.optional(note);
        if (cleanedNote != null) {
            ticket.setStatusNote(cleanedNote);
        }
        if (to == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(now);
        } else if (to == TicketStatus.CLOSED) {
            ticket.setClosedAt(now);
        } else if (from == TicketStatus.RESOLVED || from == TicketStatus.CLOSED) {
            ticket.setResolvedAt(null);
            ticket.setClosedAt(null);
        }
        return ticket;
    }

    public Ticket retag(long id, Impact impact, Urgency urgency) {
        Ticket ticket = get(id);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Closed tickets stay as they were triaged. Reopen the ticket first.");
        }
        Priority priority = TriageMatrix.priorityFor(impact, urgency);
        ticket.setImpact(impact);
        ticket.setUrgency(urgency);
        ticket.setPriority(priority);
        ticket.setDueAt(SlaPolicy.dueAt(ticket.getCreatedAt(), priority));
        ticket.setUpdatedAt(clock.instant());
        return ticket;
    }

    public Ticket assign(long id, String assignee) {
        Ticket ticket = get(id);
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Closed tickets cannot be reassigned. Reopen the ticket first.");
        }
        ticket.setAssignee(Text.optional(assignee));
        ticket.setUpdatedAt(clock.instant());
        if (ticket.getAssignee() != null && ticket.getStatus() == TicketStatus.NEW) {
            ticket.setStatus(TicketStatus.TRIAGED);
        }
        return ticket;
    }

    private void applyContent(Ticket ticket, NewTicket request) {
        ticket.setTitle(Text.required(request.title()));
        ticket.setDescription(Text.required(request.description()));
        ticket.setCategory(request.category());
        ticket.setImpact(request.impact());
        ticket.setUrgency(request.urgency());
        ticket.setPriority(TriageMatrix.priorityFor(request.impact(), request.urgency()));
        ticket.setRequester(Text.required(request.requester()));
        ticket.setAssignee(Text.optional(request.assignee()));
    }

    private List<Ticket> find(TicketStatus status, Priority priority) {
        if (status != null && priority != null) {
            return tickets.findByStatusAndPriorityOrderByCreatedAtDesc(status, priority);
        }
        if (status != null) {
            return tickets.findByStatusOrderByCreatedAtDesc(status);
        }
        if (priority != null) {
            return tickets.findByPriorityOrderByCreatedAtDesc(priority);
        }
        return tickets.findAllByOrderByCreatedAtDesc();
    }

    private static String temporaryNumber() {
        return "TMP-" + UUID.randomUUID();
    }
}
