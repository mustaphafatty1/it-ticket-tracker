package com.helpdesk.tracker.service;

public final class Text {

    private Text() {
    }

    public static String required(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    public static String optional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
