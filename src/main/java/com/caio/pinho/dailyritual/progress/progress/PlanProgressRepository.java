package com.caio.pinho.dailyritual.progress.progress;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanProgressRepository extends JpaRepository<PlanProgress, Long> {

	Optional<PlanProgress> findByUserIdAndPlanId(Long userId, Long planId);

	List<PlanProgress> findAllByUserId(Long userId);
}
