package com.helpdesk.tracker.domain;

public enum DefectStatus {
    OPEN("Open"),
    IN_REVIEW("In review"),
    CLOSED("Closed");

    private final String label;

    DefectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String actionLabel() {
        return switch (this) {
            case OPEN -> "Reopen";
            case IN_REVIEW -> "Send to review";
            case CLOSED -> "Close";
        };
    }
}
