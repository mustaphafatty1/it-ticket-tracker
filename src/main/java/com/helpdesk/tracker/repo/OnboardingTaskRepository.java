package com.helpdesk.tracker.repo;

import com.helpdesk.tracker.model.OnboardingTask;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OnboardingTaskRepository extends JpaRepository<OnboardingTask, Long> {

    Optional<OnboardingTask> findByIdAndHireId(Long id, Long hireId);
}
