package com.helpdesk.tracker.domain;

public enum TicketCategory {
    HARDWARE("Hardware"),
    SOFTWARE("Software"),
    ACCESS("Access"),
    NETWORK("Network"),
    ACCOUNT("Account"),
    OTHER("Other");

    private final String label;

    TicketCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
