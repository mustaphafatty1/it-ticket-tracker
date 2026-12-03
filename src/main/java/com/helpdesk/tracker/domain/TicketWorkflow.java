package com.helpdesk.tracker.domain;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Allowed ticket moves:
 *
 * <pre>
 * NEW → TRIAGED or IN_PROGRESS
 * TRIAGED → IN_PROGRESS or WAITING
 * IN_PROGRESS → WAITING or RESOLVED
 * WAITING → IN_PROGRESS or RESOLVED
 * RESOLVED → CLOSED or IN_PROGRESS (reopen)
 * CLOSED → IN_PROGRESS (reopen)
 * </pre>
 *
 * Reopening clears the resolution time and puts the ticket back on the original clock.
 */
public final class TicketWorkflow {

    private static final Map<TicketStatus, List<TicketStatus>> NEXT = new EnumMap<>(TicketStatus.class);

    static {
        NEXT.put(TicketStatus.NEW, List.of(TicketStatus.TRIAGED, TicketStatus.IN_PROGRESS));
        NEXT.put(TicketStatus.TRIAGED, List.of(TicketStatus.IN_PROGRESS, TicketStatus.WAITING));
        NEXT.put(TicketStatus.IN_PROGRESS, List.of(TicketStatus.WAITING, TicketStatus.RESOLVED));
        NEXT.put(TicketStatus.WAITING, List.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED));
        NEXT.put(TicketStatus.RESOLVED, List.of(TicketStatus.CLOSED, TicketStatus.IN_PROGRESS));
        NEXT.put(TicketStatus.CLOSED, List.of(TicketStatus.IN_PROGRESS));
    }

    private TicketWorkflow() {
    }

    public static boolean canTransition(TicketStatus from, TicketStatus to) {
        if (from == to) {
            return true;
        }
        return NEXT.get(from).contains(to);
    }

    public static List<TicketStatus> allowedTargets(TicketStatus from) {
        return NEXT.get(from);
    }

    public static Map<TicketStatus, List<TicketStatus>> transitions() {
        return Map.copyOf(NEXT);
    }

    public static void requireChange(TicketStatus from, TicketStatus to) {
        if (from == to || !NEXT.get(from).contains(to)) {
            throw new InvalidTransitionException(from, to);
        }
    }
}
