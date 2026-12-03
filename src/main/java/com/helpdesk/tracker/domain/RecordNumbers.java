package com.helpdesk.tracker.domain;

public final class RecordNumbers {

    private RecordNumbers() {
    }

    public static String ticket(long id) {
        return String.format("HD-%04d", id);
    }

    public static String defect(long id) {
        return String.format("QC-%04d", id);
    }
}
