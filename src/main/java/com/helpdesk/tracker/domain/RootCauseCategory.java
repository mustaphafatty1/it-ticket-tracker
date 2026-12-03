package com.helpdesk.tracker.domain;

public enum RootCauseCategory {
    PROCESS("Process"),
    TRAINING("Training"),
    CONFIGURATION("Configuration"),
    HARDWARE("Hardware"),
    SOFTWARE("Software"),
    COMMUNICATION("Communication");

    private final String label;

    RootCauseCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
