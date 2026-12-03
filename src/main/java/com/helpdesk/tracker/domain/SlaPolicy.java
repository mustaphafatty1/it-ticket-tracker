package com.helpdesk.tracker.domain;

import java.time.Duration;
import java.time.Instant;

/**
 * Resolution targets are clock hours from the moment the ticket is opened.
 * The due instant is always {@code createdAt + target}, including after a re-triage.
 *
 * <ul>
 *   <li>Resolved or closed on or before the due instant: {@link SlaStatus#MET}.</li>
 *   <li>Resolved or closed after the due instant: {@link SlaStatus#BREACHED}.</li>
 *   <li>Still open at or after the due instant: {@link SlaStatus#BREACHED}.</li>
 *   <li>Still open at or beyond {@link #AT_RISK_PERCENT}% of the target: {@link SlaStatus#AT_RISK}.</li>
 *   <li>Otherwise: {@link SlaStatus#ON_TRACK}.</li>
 * </ul>
 *
 * Closing a ticket does not change the SLA result. The result uses {@code resolvedAt}, not {@code closedAt}.
 */
public final class SlaPolicy {

    public static final int AT_RISK_PERCENT = 75;

    private SlaPolicy() {
    }

    public static Instant dueAt(Instant createdAt, Priority priority) {
        return createdAt.plus(Duration.ofHours(priority.getResolutionHours()));
    }

    public static SlaStatus evaluate(Instant createdAt, Instant dueAt, Instant resolvedAt, Instant now) {
        if (resolvedAt != null) {
            return resolvedAt.isAfter(dueAt) ? SlaStatus.BREACHED : SlaStatus.MET;
        }
        if (!now.isBefore(dueAt)) {
            return SlaStatus.BREACHED;
        }
        long targetMillis = Duration.between(createdAt, dueAt).toMillis();
        long elapsedMillis = Math.max(0, Duration.between(createdAt, now).toMillis());
        if (targetMillis > 0 && elapsedMillis * 100 >= targetMillis * AT_RISK_PERCENT) {
            return SlaStatus.AT_RISK;
        }
        return SlaStatus.ON_TRACK;
    }
}
