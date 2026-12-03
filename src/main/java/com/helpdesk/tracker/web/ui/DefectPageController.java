package com.helpdesk.tracker.web.ui;

import com.helpdesk.tracker.domain.BusinessRuleException;
import com.helpdesk.tracker.domain.DefectStatus;
import com.helpdesk.tracker.domain.InvalidTransitionException;
import com.helpdesk.tracker.model.Defect;
import com.helpdesk.tracker.service.DefectService;
import com.helpdesk.tracker.service.TicketService;
import com.helpdesk.tracker.web.ui.form.DefectForm;
import com.helpdesk.tracker.web.view.DefectView;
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
public class DefectPageController {

    private final DefectService defects;
    private final TicketService tickets;

    public DefectPageController(DefectService defects, TicketService tickets) {
        this.defects = defects;
        this.tickets = tickets;
    }

    @GetMapping("/quality")
    public String list(Model model) {
        model.addAttribute("defects", defects.list());
        return "quality";
    }

    @GetMapping("/quality/new")
    public String form(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new DefectForm());
        }
        prepareForm(model, false, "/quality");
        return "defect-form";
    }

    @PostMapping("/quality")
    public String create(@Valid @ModelAttribute("form") DefectForm form,
                         BindingResult errors,
                         Model model,
                         RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            prepareForm(model, false, "/quality");
            return "defect-form";
        }
        Defect defect = defects.create(form.toCommand());
        redirect.addFlashAttribute("message", "Logged " + defect.getNumber() + ".");
        return "redirect:/quality/" + defect.getId();
    }

    @GetMapping("/quality/{id}")
    public String detail(@PathVariable long id, Model model) {
        DefectView defect = defects.getView(id);
        model.addAttribute("defect", defect);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", DefectForm.from(defect));
        }
        prepareForm(model, true, "/quality/" + id);
        return "defect-detail";
    }

    @PostMapping("/quality/{id}")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute("form") DefectForm form,
                         BindingResult errors,
                         Model model,
                         RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            model.addAttribute("defect", defects.getView(id));
            prepareForm(model, true, "/quality/" + id);
            return "defect-detail";
        }
        try {
            defects.update(id, form.toCommand());
            redirect.addFlashAttribute("message", "Defect updated.");
        } catch (BusinessRuleException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/quality/" + id;
    }

    @PostMapping("/quality/{id}/status")
    public String status(@PathVariable long id,
                         @RequestParam DefectStatus status,
                         RedirectAttributes redirect) {
        try {
            defects.changeStatus(id, status);
            redirect.addFlashAttribute("message", "Defect status updated.");
        } catch (InvalidTransitionException | BusinessRuleException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/quality/" + id;
    }

    private void prepareForm(Model model, boolean editing, String formAction) {
        model.addAttribute("editing", editing);
        model.addAttribute("formAction", formAction);
        model.addAttribute("ticketChoices", tickets.list(null, null));
    }
}
