package com.caio.pinho.dailyritual.progress.progress;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "tb_plan_progress")
public class PlanProgress {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "co_seq_plan_progress")
	private Long id;

	@Column(name = "co_user", nullable = false)
	private Long userId;

	@Column(name = "co_plan", nullable = false)
	private Long planId;

	@Column(name = "nu_completed_sessions", nullable = false)
	private Integer completedSessions;

	@Column(name = "nu_current_streak", nullable = false)
	private Integer currentStreak;

	@Column(name = "nu_weekly_completed", nullable = false)
	private Integer weeklyCompleted;

	@Column(name = "dt_last_completed_on")
	private java.time.LocalDate lastCompletedOn;
}
