package com.helpdesk.tracker.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SlaMetricsTest {

    @Test
    void openTicketsInsideTheWindowAreLeftOutOfTheSample() {
        assertThat(SlaMetrics.inSample(TicketStatus.IN_PROGRESS, SlaStatus.ON_TRACK)).isFalse();
        assertThat(SlaMetrics.inSample(TicketStatus.WAITING, SlaStatus.AT_RISK)).isFalse();
        assertThat(SlaMetrics.inSample(TicketStatus.IN_PROGRESS, SlaStatus.BREACHED)).isTrue();
        assertThat(SlaMetrics.inSample(TicketStatus.RESOLVED, SlaStatus.MET)).isTrue();
        assertThat(SlaMetrics.inSample(TicketStatus.CLOSED, SlaStatus.BREACHED)).isTrue();
    }

    @Test
    void complianceRoundsToOneDecimal() {
        assertThat(SlaMetrics.compliancePercent(0, 0)).isNull();
        assertThat(SlaMetrics.compliancePercent(3, 5)).isEqualTo(60.0);
        assertThat(SlaMetrics.compliancePercent(1, 3)).isEqualTo(33.3);
        assertThat(SlaMetrics.compliancePercent(2, 3)).isEqualTo(66.7);
        assertThat(SlaMetrics.compliancePercent(1, 1)).isEqualTo(100.0);
    }

    @Test
    void meanHoursRoundsToOneDecimal() {
        long eightHoursAndABit = Math.round(8.375 * 3_600_000d);
        assertThat(SlaMetrics.meanHours(0, 0)).isNull();
        assertThat(SlaMetrics.meanHours(eightHoursAndABit, 1)).isEqualTo(8.4);
    }
}
