package com.helpdesk.tracker.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Impact × urgency priority matrix used by the help desk.
 *
 * <pre>
 * Impact \ Urgency | High | Medium | Low
 * High             | P1   | P2     | P3
 * Medium           | P2   | P3     | P4
 * Low              | P3   | P4     | P4
 * </pre>
 *
 * Priority is derived. Agents set impact and urgency; they do not pick a priority by hand.
 */
public final class TriageMatrix {

    private TriageMatrix() {
    }

    public record Cell(Impact impact, Urgency urgency, Priority priority) {
    }

    public record Row(Impact impact, List<Priority> priorities) {
    }

    public static Priority priorityFor(Impact impact, Urgency urgency) {
        return switch (impact) {
            case HIGH -> switch (urgency) {
                case HIGH -> Priority.P1;
                case MEDIUM -> Priority.P2;
                case LOW -> Priority.P3;
            };
            case MEDIUM -> switch (urgency) {
                case HIGH -> Priority.P2;
                case MEDIUM -> Priority.P3;
                case LOW -> Priority.P4;
            };
            case LOW -> switch (urgency) {
                case HIGH -> Priority.P3;
                case MEDIUM, LOW -> Priority.P4;
            };
        };
    }

    public static String explain(Impact impact, Urgency urgency) {
        Priority priority = priorityFor(impact, urgency);
        return impact.getLabel() + " impact + " + urgency.getLabel().toLowerCase()
                + " urgency = " + priority.getLabel()
                + ". Resolution target: " + priority.getResolutionHours() + " hours.";
    }

    public static List<Cell> cells() {
        List<Cell> cells = new ArrayList<>();
        for (Impact impact : Impact.values()) {
            for (Urgency urgency : Urgency.values()) {
                cells.add(new Cell(impact, urgency, priorityFor(impact, urgency)));
            }
        }
        return List.copyOf(cells);
    }

    public static List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        for (Impact impact : Impact.values()) {
            List<Priority> priorities = new ArrayList<>();
            for (Urgency urgency : Urgency.values()) {
                priorities.add(priorityFor(impact, urgency));
            }
            rows.add(new Row(impact, List.copyOf(priorities)));
        }
        return List.copyOf(rows);
    }
}
