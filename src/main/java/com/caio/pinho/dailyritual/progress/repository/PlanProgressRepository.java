package com.caio.pinho.dailyritual.progress.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.caio.pinho.dailyritual.progress.model.PlanProgress;

public interface PlanProgressRepository extends JpaRepository<PlanProgress, Long> {

	Optional<PlanProgress> findByUserIdAndPlanId(Long userId, Long planId);

	List<PlanProgress> findAllByUserId(Long userId);
}
