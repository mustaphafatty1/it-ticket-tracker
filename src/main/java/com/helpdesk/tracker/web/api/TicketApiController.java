package com.helpdesk.tracker.web.api;

import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.model.Ticket;
import com.helpdesk.tracker.service.TicketService;
import com.helpdesk.tracker.web.api.dto.AssignmentRequest;
import com.helpdesk.tracker.web.api.dto.CreateTicketRequest;
import com.helpdesk.tracker.web.api.dto.StatusChangeRequest;
import com.helpdesk.tracker.web.api.dto.TriageRequest;
import com.helpdesk.tracker.web.view.TicketView;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/tickets")
public class TicketApiController {

    private final TicketService tickets;

    public TicketApiController(TicketService tickets) {
        this.tickets = tickets;
    }

    @GetMapping
    public List<TicketView> list(@RequestParam(required = false) TicketStatus status,
                                 @RequestParam(required = false) Priority priority) {
        return tickets.list(status, priority);
    }

    @GetMapping("/{id}")
    public TicketView get(@PathVariable long id) {
        return tickets.getView(id);
    }

    @PostMapping
    public ResponseEntity<TicketView> create(@Valid @RequestBody CreateTicketRequest request) {
        Ticket ticket = tickets.create(request.toCommand());
        TicketView body = tickets.getView(ticket.getId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(ticket.getId())
                .toUri();
        return ResponseEntity.created(location).body(body);
    }

    @PostMapping("/{id}/status")
    public TicketView changeStatus(@PathVariable long id, @Valid @RequestBody StatusChangeRequest request) {
        tickets.changeStatus(id, request.status(), request.note());
        return tickets.getView(id);
    }

    @PostMapping("/{id}/triage")
    public TicketView retag(@PathVariable long id, @Valid @RequestBody TriageRequest request) {
        tickets.retag(id, request.impact(), request.urgency());
        return tickets.getView(id);
    }

    @PostMapping("/{id}/assignment")
    public TicketView assign(@PathVariable long id, @Valid @RequestBody AssignmentRequest request) {
        String assignee = request == null ? null : request.assignee();
        tickets.assign(id, assignee);
        return tickets.getView(id);
    }
}
