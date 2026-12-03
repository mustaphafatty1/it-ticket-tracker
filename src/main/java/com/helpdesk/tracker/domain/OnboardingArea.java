package com.helpdesk.tracker.domain;

public enum OnboardingArea {
    ACCOUNT("Accounts"),
    HARDWARE("Hardware"),
    ACCESS("Access");

    private final String label;

    OnboardingArea(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
