package com.helpdesk.tracker.domain;

public enum TaskStatus {
    PENDING("Pending"),
    DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
