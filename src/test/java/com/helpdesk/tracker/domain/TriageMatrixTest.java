package com.helpdesk.tracker.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

class TriageMatrixTest {

    @ParameterizedTest
    @CsvSource({
            "HIGH,HIGH,P1",
            "HIGH,MEDIUM,P2",
            "HIGH,LOW,P3",
            "MEDIUM,HIGH,P2",
            "MEDIUM,MEDIUM,P3",
            "MEDIUM,LOW,P4",
            "LOW,HIGH,P3",
            "LOW,MEDIUM,P4",
            "LOW,LOW,P4"
    })
    void priorityMatrix(Impact impact, Urgency urgency, Priority expected) {
        assertThat(TriageMatrix.priorityFor(impact, urgency)).isEqualTo(expected);
    }

    @Test
    void everyPairIsCoveredOnce() {
        Set<String> pairs = new HashSet<>();
        for (TriageMatrix.Cell cell : TriageMatrix.cells()) {
            assertThat(cell.priority()).isEqualTo(TriageMatrix.priorityFor(cell.impact(), cell.urgency()));
            pairs.add(cell.impact() + "/" + cell.urgency());
        }
        assertThat(pairs).hasSize(Impact.values().length * Urgency.values().length);
    }

    @Test
    void explanationNamesThePriorityAndTarget() {
        String reason = TriageMatrix.explain(Impact.HIGH, Urgency.MEDIUM);
        assertThat(reason).isEqualTo("High impact + medium urgency = P2 High. Resolution target: 8 hours.");
    }

    @Test
    void resolutionTargetsMatchThePublishedTable() {
        assertThat(Priority.P1.getResolutionHours()).isEqualTo(4);
        assertThat(Priority.P2.getResolutionHours()).isEqualTo(8);
        assertThat(Priority.P3.getResolutionHours()).isEqualTo(24);
        assertThat(Priority.P4.getResolutionHours()).isEqualTo(72);
    }
}
