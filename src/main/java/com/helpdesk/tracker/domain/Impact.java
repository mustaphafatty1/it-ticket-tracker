package com.helpdesk.tracker.domain;

public enum Impact {
    HIGH("High", "A whole team, site, or critical service is affected"),
    MEDIUM("Medium", "A department or several people are affected"),
    LOW("Low", "One person is affected, and a workaround exists");

    private final String label;
    private final String description;

    Impact(String label, String description) {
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
