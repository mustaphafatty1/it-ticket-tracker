package com.helpdesk.tracker.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class SlaPolicyTest {

    private final Instant opened = Instant.parse("2026-06-01T12:00:00Z");

    @Test
    void dueInstantIsCreatedPlusThePriorityTarget() {
        assertThat(SlaPolicy.dueAt(opened, Priority.P1)).isEqualTo(opened.plus(Duration.ofHours(4)));
        assertThat(SlaPolicy.dueAt(opened, Priority.P2)).isEqualTo(opened.plus(Duration.ofHours(8)));
        assertThat(SlaPolicy.dueAt(opened, Priority.P3)).isEqualTo(opened.plus(Duration.ofHours(24)));
        assertThat(SlaPolicy.dueAt(opened, Priority.P4)).isEqualTo(opened.plus(Duration.ofHours(72)));
    }

    @Test
    void openTicketMovesFromOnTrackToAtRiskAtSeventyFivePercent() {
        Instant due = SlaPolicy.dueAt(opened, Priority.P1);
        Instant justUnder = opened.plus(Duration.ofMinutes(179));
        Instant atThreshold = opened.plus(Duration.ofMinutes(180));

        assertThat(SlaPolicy.evaluate(opened, due, null, justUnder)).isEqualTo(SlaStatus.ON_TRACK);
        assertThat(SlaPolicy.evaluate(opened, due, null, atThreshold)).isEqualTo(SlaStatus.AT_RISK);
    }

    @Test
    void openTicketBreachesAtTheDueInstant() {
        Instant due = SlaPolicy.dueAt(opened, Priority.P1);
        Instant stillInside = due.minusSeconds(1);

        assertThat(SlaPolicy.evaluate(opened, due, null, stillInside)).isEqualTo(SlaStatus.AT_RISK);
        assertThat(SlaPolicy.evaluate(opened, due, null, due)).isEqualTo(SlaStatus.BREACHED);
        assertThat(SlaPolicy.evaluate(opened, due, null, due.plusSeconds(1))).isEqualTo(SlaStatus.BREACHED);
    }

    @Test
    void resolvingOnTheDueInstantMeetsTheTarget() {
        Instant due = SlaPolicy.dueAt(opened, Priority.P2);

        assertThat(SlaPolicy.evaluate(opened, due, due, due.plus(Duration.ofDays(2)))).isEqualTo(SlaStatus.MET);
        assertThat(SlaPolicy.evaluate(opened, due, due.plusSeconds(1), due.plusSeconds(1))).isEqualTo(SlaStatus.BREACHED);
        assertThat(SlaPolicy.evaluate(opened, due, opened.plus(Duration.ofHours(1)), due.plus(Duration.ofHours(5))))
                .isEqualTo(SlaStatus.MET);
    }

    @Test
    void aClockBehindTheOpenTimeStaysOnTrack() {
        Instant due = SlaPolicy.dueAt(opened, Priority.P3);
        assertThat(SlaPolicy.evaluate(opened, due, null, opened.minusSeconds(5))).isEqualTo(SlaStatus.ON_TRACK);
    }
}
