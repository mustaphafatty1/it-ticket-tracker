package com.helpdesk.tracker.repo;

import com.helpdesk.tracker.domain.Priority;
import com.helpdesk.tracker.domain.TicketStatus;
import com.helpdesk.tracker.model.Ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByOrderByCreatedAtDesc();

    List<Ticket> findByStatusOrderByCreatedAtDesc(TicketStatus status);

    List<Ticket> findByPriorityOrderByCreatedAtDesc(Priority priority);

    List<Ticket> findByStatusAndPriorityOrderByCreatedAtDesc(TicketStatus status, Priority priority);
}
