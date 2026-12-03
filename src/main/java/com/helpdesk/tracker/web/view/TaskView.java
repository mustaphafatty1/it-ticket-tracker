package com.helpdesk.tracker.web.view;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.helpdesk.tracker.domain.OnboardingArea;
import com.helpdesk.tracker.domain.TaskStatus;
import com.helpdesk.tracker.model.OnboardingTask;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public record TaskView(
        long id,
        OnboardingArea area,
        String title,
        String details,
        TaskStatus status,
        String owner,
        Instant completedAt
) {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    public static TaskView from(OnboardingTask task) {
        return new TaskView(
                task.getId(),
                task.getArea(),
                task.getTitle(),
                task.getDetails(),
                task.getStatus(),
                task.getOwner(),
                task.getCompletedAt()
        );
    }

    @JsonProperty("done")
    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    @JsonIgnore
    public String completedLabel() {
        return completedAt == null ? "" : FORMAT.format(completedAt);
    }
}
