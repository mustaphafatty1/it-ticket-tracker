package com.helpdesk.tracker.domain;

public enum Priority {
    P1("P1", "Critical", 4),
    P2("P2", "High", 8),
    P3("P3", "Medium", 24),
    P4("P4", "Low", 72);

    private final String code;
    private final String name;
    private final int resolutionHours;

    Priority(String code, String name, int resolutionHours) {
        this.code = code;
        this.name = name;
        this.resolutionHours = resolutionHours;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getLabel() {
        return code + " " + name;
    }

    public int getResolutionHours() {
        return resolutionHours;
    }
}
