package com.helpdesk.tracker.domain;

public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException(Enum<?> from, Enum<?> to) {
        super("Cannot move from " + label(from) + " to " + label(to) + ".");
    }

    private static String label(Enum<?> value) {
        if (value instanceof TicketStatus status) {
            return status.getLabel();
        }
        if (value instanceof DefectStatus status) {
            return status.getLabel();
        }
        return value.name();
    }
}
