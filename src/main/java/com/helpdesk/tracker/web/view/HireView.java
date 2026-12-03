package com.helpdesk.tracker.web.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.helpdesk.tracker.domain.HireStatus;
import com.helpdesk.tracker.domain.OnboardingArea;
import com.helpdesk.tracker.model.NewHire;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record HireView(
        long id,
        String name,
        String roleTitle,
        String department,
        LocalDate startDate,
        String manager,
        HireStatus status,
        List<TaskView> tasks
) {
    public static HireView from(NewHire hire) {
        List<TaskView> tasks = hire.getTasks().stream().map(TaskView::from).toList();
        return new HireView(
                hire.getId(),
                hire.getName(),
                hire.getRoleTitle(),
                hire.getDepartment(),
                hire.getStartDate(),
                hire.getManager(),
                hire.getStatus(),
                tasks
        );
    }

    @JsonProperty("doneCount")
    public int doneCount() {
        return (int) tasks.stream().filter(TaskView::isDone).count();
    }

    @JsonProperty("totalCount")
    public int totalCount() {
        return tasks.size();
    }

    @JsonProperty("percent")
    public int percent() {
        if (tasks.isEmpty()) {
            return 0;
        }
        return (doneCount() * 100) / totalCount();
    }

    @JsonProperty("tasksByArea")
    public Map<OnboardingArea, List<TaskView>> tasksByArea() {
        Map<OnboardingArea, List<TaskView>> grouped = new EnumMap<>(OnboardingArea.class);
        for (OnboardingArea area : OnboardingArea.values()) {
            grouped.put(area, new ArrayList<>());
        }
        for (TaskView task : tasks) {
            grouped.get(task.area()).add(task);
        }
        return grouped;
    }
}
