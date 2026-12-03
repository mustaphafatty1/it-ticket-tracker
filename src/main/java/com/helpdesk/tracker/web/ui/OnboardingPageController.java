package com.helpdesk.tracker.web.ui;

import com.helpdesk.tracker.domain.TaskStatus;
import com.helpdesk.tracker.model.NewHire;
import com.helpdesk.tracker.service.OnboardingService;
import com.helpdesk.tracker.web.ui.form.HireForm;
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
public class OnboardingPageController {

    private final OnboardingService onboarding;

    public OnboardingPageController(OnboardingService onboarding) {
        this.onboarding = onboarding;
    }

    @GetMapping("/onboarding")
    public String list(Model model) {
        model.addAttribute("hires", onboarding.list());
        return "onboarding";
    }

    @GetMapping("/onboarding/new")
    public String form(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new HireForm());
        }
        return "hire-form";
    }

    @PostMapping("/onboarding")
    public String create(@Valid @ModelAttribute("form") HireForm form,
                         BindingResult errors,
                         RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "hire-form";
        }
        NewHire hire = onboarding.openChecklist(form.toCommand());
        redirect.addFlashAttribute("message", "Checklist opened for " + hire.getName() + ".");
        return "redirect:/onboarding/" + hire.getId();
    }

    @GetMapping("/onboarding/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("hire", onboarding.getView(id));
        return "hire-detail";
    }

    @PostMapping("/onboarding/{hireId}/tasks/{taskId}")
    public String updateTask(@PathVariable long hireId,
                             @PathVariable long taskId,
                             @RequestParam TaskStatus status,
                             RedirectAttributes redirect) {
        onboarding.updateTask(hireId, taskId, status);
        redirect.addFlashAttribute("message", status == TaskStatus.DONE ? "Task marked done." : "Task reopened.");
        return "redirect:/onboarding/" + hireId;
    }
}
