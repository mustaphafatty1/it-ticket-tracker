package com.helpdesk.tracker.domain;

/**
 * SLA compliance counts a ticket once its outcome is known:
 * it is resolved, closed, or still open and already breached.
 * Open tickets that are still inside the window are left out of the percentage.
 * A ticket counts as met only when its SLA status is {@link SlaStatus#MET}.
 *
 * Mean time to resolve is the average clock time from open to {@code resolvedAt}.
 */
public final class SlaMetrics {

    private SlaMetrics() {
    }

    public static boolean inSample(TicketStatus status, SlaStatus slaStatus) {
        return !status.isOpen() || slaStatus == SlaStatus.BREACHED;
    }

    public static Double compliancePercent(long met, long sample) {
        if (sample == 0) {
            return null;
        }
        return Math.round((met * 1000.0) / sample) / 10.0;
    }

    public static Double meanHours(long totalMillis, long count) {
        if (count == 0) {
            return null;
        }
        return Math.round(((totalMillis / (double) count) / 3_600_000d) * 10.0) / 10.0;
    }
}
