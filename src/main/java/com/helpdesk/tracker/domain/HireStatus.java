package com.helpdesk.tracker.domain;

public enum HireStatus {
    NOT_STARTED("Not started"),
    IN_PROGRESS("In progress"),
    COMPLETE("Complete");

    private final String label;

    HireStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
