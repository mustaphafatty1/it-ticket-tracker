package com.helpdesk.tracker.web.api;

import com.helpdesk.tracker.model.NewHire;
import com.helpdesk.tracker.service.OnboardingService;
import com.helpdesk.tracker.web.api.dto.CreateHireRequest;
import com.helpdesk.tracker.web.api.dto.TaskUpdateRequest;
import com.helpdesk.tracker.web.view.HireView;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/onboarding/hires")
public class OnboardingApiController {

    private final OnboardingService onboarding;

    public OnboardingApiController(OnboardingService onboarding) {
        this.onboarding = onboarding;
    }

    @GetMapping
    public List<HireView> list() {
        return onboarding.list();
    }

    @GetMapping("/{id}")
    public HireView get(@PathVariable long id) {
        return onboarding.getView(id);
    }

    @PostMapping
    public ResponseEntity<HireView> create(@Valid @RequestBody CreateHireRequest request) {
        NewHire hire = onboarding.openChecklist(request.toCommand());
        HireView body = onboarding.getView(hire.getId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(hire.getId())
                .toUri();
        return ResponseEntity.created(location).body(body);
    }

    @PostMapping("/{hireId}/tasks/{taskId}")
    public HireView updateTask(@PathVariable long hireId,
                               @PathVariable long taskId,
                               @Valid @RequestBody TaskUpdateRequest request) {
        return onboarding.updateTask(hireId, taskId, request.status());
    }
}
