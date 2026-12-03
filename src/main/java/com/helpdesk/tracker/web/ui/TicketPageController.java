package com.helpdesk.tracker.web.ui;

import com.helpdesk.tracker.domain.BusinessRuleException;
import com.helpdesk.tracker.domain.Impact;
import com.helpdesk.tracker.domain.InvalidTransitionException;
import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.domain.Urgency;
import com.helpdesk.tracker.model.Ticket;
import com.helpdesk.tracker.service.TicketService;
import com.helpdesk.tracker.web.ui.form.TicketForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TicketPageController {

    private final TicketService tickets;

    public TicketPageController(TicketService tickets) {
        this.tickets = tickets;
    }

    @GetMapping("/tickets")
    public String list(@RequestParam(required = false) TicketStatus status,
                       @RequestParam(required = false) Priority priority,
                       Model model) {
        model.addAttribute("tickets", tickets.list(status, priority));
        model.addAttribute("statusFilter", status);
        model.addAttribute("priorityFilter", priority);
        return "tickets";
    }

    @GetMapping("/tickets/new")
    public String form(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new TicketForm());
        }
        return "ticket-form";
    }

    @PostMapping("/tickets")
    public String create(@Valid @ModelAttribute("form") TicketForm form,
                         BindingResult errors,
                         RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "ticket-form";
        }
        Ticket ticket = tickets.create(form.toCommand());
        redirect.addFlashAttribute("message", "Opened " + ticket.getNumber() + ".");
        return "redirect:/tickets/" + ticket.getId();
    }

    @GetMapping("/tickets/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("ticket", tickets.getView(id));
        return "ticket-detail";
    }

    @PostMapping("/tickets/{id}/status")
    public String status(@PathVariable long id,
                         @RequestParam TicketStatus status,
                         @RequestParam(required = false) String note,
                         RedirectAttributes redirect) {
        try {
            tickets.changeStatus(id, status, note);
            redirect.addFlashAttribute("message", "Status updated.");
        } catch (InvalidTransitionException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/triage")
    public String triage(@PathVariable long id,
                         @RequestParam Impact impact,
                         @RequestParam Urgency urgency,
                         RedirectAttributes redirect) {
        try {
            tickets.retag(id, impact, urgency);
            redirect.addFlashAttribute("message", "Triage updated. The due time was recalculated from the original open time.");
        } catch (BusinessRuleException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/assignment")
    public String assign(@PathVariable long id,
                         @RequestParam(required = false) String assignee,
                         RedirectAttributes redirect) {
        try {
            tickets.assign(id, assignee);
            redirect.addFlashAttribute("message", "Assignment updated.");
        } catch (BusinessRuleException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/tickets/" + id;
    }
}
