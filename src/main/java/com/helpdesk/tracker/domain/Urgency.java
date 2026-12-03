package com.helpdesk.tracker.domain;

public enum Urgency {
    HIGH("High", "Work is stopped, or the deadline is today"),
    MEDIUM("Medium", "Work is degraded and should be fixed today"),
    LOW("Low", "This can wait for the next planned window");

    private final String label;
    private final String description;

    Urgency(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
