package com.helpdesk.tracker.service;

import com.helpdesk.tracker.domain.DemoDirectory;
import com.helpdesk.tracker.domain.HireStatus;
import com.helpdesk.tracker.domain.NotFoundException;
import com.helpdesk.tracker.domain.OnboardingTemplate;
import com.helpdesk.tracker.domain.TaskStatus;
import com.helpdesk.tracker.model.NewHire;
import com.helpdesk.tracker.model.OnboardingTask;
import com.helpdesk.tracker.repo.NewHireRepository;
import com.helpdesk.tracker.repo.OnboardingTaskRepository;
import com.helpdesk.tracker.web.view.HireView;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OnboardingService {

    private final NewHireRepository hires;
    private final OnboardingTaskRepository tasks;
    private final Clock clock;

    public OnboardingService(NewHireRepository hires, OnboardingTaskRepository tasks, Clock clock) {
        this.hires = hires;
        this.tasks = tasks;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<HireView> list() {
        return hires.findAllByOrderByStartDateAsc().stream().map(HireView::from).toList();
    }

    @Transactional(readOnly = true)
    public HireView getView(long id) {
        return HireView.from(get(id));
    }

    public NewHire openChecklist(NewHireRequest request) {
        NewHire hire = new NewHire();
        hire.setName(Text.required(request.name()));
        hire.setRoleTitle(Text.required(request.roleTitle()));
        hire.setDepartment(Text.required(request.department()));
        hire.setStartDate(request.startDate());
        hire.setManager(Text.required(request.manager()));
        hire.setStatus(HireStatus.NOT_STARTED);
        hire.setCreatedAt(clock.instant());
        for (OnboardingTemplate.Item item : OnboardingTemplate.ITEMS) {
            OnboardingTask task = new OnboardingTask();
            task.setArea(item.area());
            task.setTitle(item.title());
            task.setDetails(item.details());
            task.setStatus(TaskStatus.PENDING);
            task.setOwner(DemoDirectory.DEFAULT_TASK_OWNER);
            hire.addTask(task);
        }
        return hires.save(hire);
    }

    public HireView updateTask(long hireId, long taskId, TaskStatus status) {
        get(hireId);
        OnboardingTask task = tasks.findByIdAndHireId(taskId, hireId)
                .orElseThrow(() -> new NotFoundException("Onboarding task", taskId));
        Instant now = clock.instant();
        task.setStatus(status);
        if (status == TaskStatus.DONE) {
            task.setCompletedAt(now);
        } else {
            task.setCompletedAt(null);
        }
        refreshHireStatus(task.getHire());
        return HireView.from(task.getHire());
    }

    private NewHire get(long id) {
        return hires.findById(id).orElseThrow(() -> new NotFoundException("New hire", id));
    }

    private void refreshHireStatus(NewHire hire) {
        long done = hire.getTasks().stream().filter(task -> task.getStatus() == TaskStatus.DONE).count();
        if (done == 0) {
            hire.setStatus(HireStatus.NOT_STARTED);
        } else if (done == hire.getTasks().size()) {
            hire.setStatus(HireStatus.COMPLETE);
        } else {
            hire.setStatus(HireStatus.IN_PROGRESS);
        }
    }
}
