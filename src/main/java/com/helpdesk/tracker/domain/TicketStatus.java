package com.helpdesk.tracker.domain;

public enum TicketStatus {
    NEW("New"),
    TRIAGED("Triaged"),
    IN_PROGRESS("In progress"),
    WAITING("Waiting"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isOpen() {
        return this != RESOLVED && this != CLOSED;
    }

    public String actionLabel() {
        return switch (this) {
            case NEW -> "Return to new";
            case TRIAGED -> "Mark triaged";
            case IN_PROGRESS -> "Start work";
            case WAITING -> "Mark waiting";
            case RESOLVED -> "Resolve";
            case CLOSED -> "Close";
        };
    }
}
