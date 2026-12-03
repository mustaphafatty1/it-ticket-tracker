package com.helpdesk.tracker.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TicketWorkflowTest {

    @ParameterizedTest
    @CsvSource({
            "NEW,TRIAGED",
            "NEW,IN_PROGRESS",
            "TRIAGED,IN_PROGRESS",
            "TRIAGED,WAITING",
            "IN_PROGRESS,WAITING",
            "IN_PROGRESS,RESOLVED",
            "WAITING,IN_PROGRESS",
            "WAITING,RESOLVED",
            "RESOLVED,CLOSED",
            "RESOLVED,IN_PROGRESS",
            "CLOSED,IN_PROGRESS"
    })
    void allowedMoves(TicketStatus from, TicketStatus to) {
        assertThat(TicketWorkflow.canTransition(from, to)).isTrue();
        TicketWorkflow.requireChange(from, to);
    }

    @ParameterizedTest
    @CsvSource({
            "NEW,CLOSED",
            "NEW,RESOLVED",
            "TRIAGED,RESOLVED",
            "IN_PROGRESS,CLOSED",
            "RESOLVED,WAITING",
            "CLOSED,RESOLVED"
    })
    void blockedMoves(TicketStatus from, TicketStatus to) {
        assertThat(TicketWorkflow.canTransition(from, to)).isFalse();
        assertThatThrownBy(() -> TicketWorkflow.requireChange(from, to))
                .isInstanceOf(InvalidTransitionException.class)
                .hasMessageContaining(from.getLabel());
    }

    @Test
    void targetsStayInDeskOrder() {
        assertThat(TicketWorkflow.allowedTargets(TicketStatus.NEW))
                .containsExactly(TicketStatus.TRIAGED, TicketStatus.IN_PROGRESS);
        assertThat(TicketWorkflow.allowedTargets(TicketStatus.IN_PROGRESS))
                .containsExactly(TicketStatus.WAITING, TicketStatus.RESOLVED);
        assertThat(TicketWorkflow.allowedTargets(TicketStatus.RESOLVED))
                .containsExactly(TicketStatus.CLOSED, TicketStatus.IN_PROGRESS);
    }

    @Test
    void stayingPutIsNotAChange() {
        assertThat(TicketWorkflow.canTransition(TicketStatus.NEW, TicketStatus.NEW)).isTrue();
        assertThatThrownBy(() -> TicketWorkflow.requireChange(TicketStatus.NEW, TicketStatus.NEW))
                .isInstanceOf(InvalidTransitionException.class);
    }
}
