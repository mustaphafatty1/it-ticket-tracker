package com.helpdesk.tracker.repo;

import com.helpdesk.tracker.model.NewHire;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewHireRepository extends JpaRepository<NewHire, Long> {

    List<NewHire> findAllByOrderByStartDateAsc();
}
