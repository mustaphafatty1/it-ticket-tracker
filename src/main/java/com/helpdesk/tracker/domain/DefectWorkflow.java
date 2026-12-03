package com.helpdesk.tracker.domain;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * OPEN → IN_REVIEW or CLOSED
 * IN_REVIEW → OPEN or CLOSED
 * CLOSED → OPEN
 *
 * Closing requires a corrective action. That check lives in the defect service.
 */
public final class DefectWorkflow {

    private static final Map<DefectStatus, List<DefectStatus>> NEXT = new EnumMap<>(DefectStatus.class);

    static {
        NEXT.put(DefectStatus.OPEN, List.of(DefectStatus.IN_REVIEW, DefectStatus.CLOSED));
        NEXT.put(DefectStatus.IN_REVIEW, List.of(DefectStatus.CLOSED, DefectStatus.OPEN));
        NEXT.put(DefectStatus.CLOSED, List.of(DefectStatus.OPEN));
    }

    private DefectWorkflow() {
    }

    public static List<DefectStatus> allowedTargets(DefectStatus from) {
        return NEXT.get(from);
    }

    public static void requireChange(DefectStatus from, DefectStatus to) {
        if (from == to || !NEXT.get(from).contains(to)) {
            throw new InvalidTransitionException(from, to);
        }
    }
}
