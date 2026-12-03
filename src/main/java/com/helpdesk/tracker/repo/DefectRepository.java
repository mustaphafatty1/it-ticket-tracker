package com.helpdesk.tracker.repo;

import com.helpdesk.tracker.model.Defect;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DefectRepository extends JpaRepository<Defect, Long> {

    List<Defect> findAllByOrderByDetectedAtDesc();

    List<Defect> findByTicketIdOrderByDetectedAtDesc(Long ticketId);
}
