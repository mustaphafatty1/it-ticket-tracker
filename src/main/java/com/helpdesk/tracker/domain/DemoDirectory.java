package com.helpdesk.tracker.domain;

import java.util.List;

/**
 * Fictional technicians used by the demo. There is no login.
 * A production desk would load assignees from the company directory.
 */
public final class DemoDirectory {

    public static final List<String> TECHNICIANS = List.of(
            "Alex Rivera",
            "Jordan Lee",
            "Sam Patel"
    );

    public static final String DEFAULT_TASK_OWNER = "IT Help Desk";

    private DemoDirectory() {
    }
}
