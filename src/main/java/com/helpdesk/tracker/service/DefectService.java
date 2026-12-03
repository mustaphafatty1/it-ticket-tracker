package com.helpdesk.tracker.service;

import com.helpdesk.tracker.domain.BusinessRuleException;
import com.helpdesk.tracker.domain.DefectStatus;
import com.helpdesk.tracker.domain.DefectWorkflow;
import com.helpdesk.tracker.domain.NotFoundException;
import com.helpdesk.tracker.domain.RecordNumbers;
import com.helpdesk.tracker.model.Defect;
import com.helpdesk.tracker.model.Ticket;
import com.helpdesk.tracker.repo.DefectRepository;
import com.helpdesk.tracker.repo.TicketRepository;
import com.helpdesk.tracker.web.view.DefectView;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DefectService {

    private final DefectRepository defects;
    private final TicketRepository tickets;
    private final Clock clock;

    public DefectService(DefectRepository defects, TicketRepository tickets, Clock clock) {
        this.defects = defects;
        this.tickets = tickets;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<DefectView> list() {
        return defects.findAllByOrderByDetectedAtDesc().stream().map(DefectView::from).toList();
    }

    @Transactional(readOnly = true)
    public DefectView getView(long id) {
        return DefectView.from(get(id));
    }

    public Defect create(NewDefect request) {
        Instant now = clock.instant();
        Defect defect = new Defect();
        apply(defect, request);
        defect.setStatus(DefectStatus.OPEN);
        defect.setDetectedAt(now);
        defect.setUpdatedAt(now);
        defect.setNumber(temporaryNumber());
        defects.saveAndFlush(defect);
        defect.setNumber(RecordNumbers.defect(defect.getId()));
        return defect;
    }

    public Defect update(long id, NewDefect request) {
        Defect defect = get(id);
        if (defect.getStatus() == DefectStatus.CLOSED) {
            throw new BusinessRuleException("Closed defects stay as logged. Reopen the defect to edit it.");
        }
        apply(defect, request);
        defect.setUpdatedAt(clock.instant());
        return defect;
    }

    public Defect changeStatus(long id, DefectStatus to) {
        Defect defect = get(id);
        DefectWorkflow.requireChange(defect.getStatus(), to);
        if (to == DefectStatus.CLOSED && Text.optional(defect.getCorrectiveAction()) == null) {
            throw new BusinessRuleException("Add a corrective action before closing a defect.");
        }
        Instant now = clock.instant();
        defect.setStatus(to);
        defect.setUpdatedAt(now);
        if (to == DefectStatus.CLOSED) {
            defect.setClosedAt(now);
        } else {
            defect.setClosedAt(null);
        }
        return defect;
    }

    private void apply(Defect defect, NewDefect request) {
        defect.setTitle(Text.required(request.title()));
        defect.setDescription(Text.required(request.description()));
        defect.setSeverity(request.severity());
        defect.setRootCause(request.rootCause());
        defect.setWhy1(Text.optional(request.why1()));
        defect.setWhy2(Text.optional(request.why2()));
        defect.setWhy3(Text.optional(request.why3()));
        defect.setWhy4(Text.optional(request.why4()));
        defect.setWhy5(Text.optional(request.why5()));
        defect.setCorrectiveAction(Text.optional(request.correctiveAction()));
        defect.setTicket(resolveTicket(request.ticketId()));
    }

    private Ticket resolveTicket(Long ticketId) {
        if (ticketId == null) {
            return null;
        }
        return tickets.findById(ticketId).orElseThrow(() -> new NotFoundException("Ticket", ticketId));
    }

    private Defect get(long id) {
        return defects.findById(id).orElseThrow(() -> new NotFoundException("Defect", id));
    }

    private static String temporaryNumber() {
        return "TMP-" + UUID.randomUUID();
    }
}
