package com.caio.pinho.dailyritual.progress.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.caio.pinho.dailyritual.progress.dto.DashboardResponse;
import com.caio.pinho.dailyritual.progress.dto.PlanProgressResponse;
import com.caio.pinho.dailyritual.progress.dto.SessionCompletedPayload;
import com.caio.pinho.dailyritual.progress.model.PlanProgress;
import com.caio.pinho.dailyritual.progress.model.ProcessedEvent;
import com.caio.pinho.dailyritual.progress.repository.PlanProgressRepository;
import com.caio.pinho.dailyritual.progress.repository.ProcessedEventRepository;

@Service
public class ProgressService {

	private final PlanProgressRepository progressRepository;
	private final ProcessedEventRepository processedEventRepository;
	private final StreakCalculator streakCalculator;
	private final Clock clock;

	public ProgressService(
			PlanProgressRepository progressRepository,
			ProcessedEventRepository processedEventRepository,
			StreakCalculator streakCalculator,
			Clock clock) {
		this.progressRepository = progressRepository;
		this.processedEventRepository = processedEventRepository;
		this.streakCalculator = streakCalculator;
		this.clock = clock;
	}

	@Transactional
	public void handleCompletedEvent(SessionCompletedPayload payload) {
		if (processedEventRepository.existsById(payload.eventId())) {
			return;
		}

		LocalDate completedOn = payload.occurredAt().toLocalDate();
		PlanProgress progress = progressRepository.findByUserIdAndPlanId(payload.userId(), payload.planId())
				.orElseGet(() -> {
					PlanProgress created = new PlanProgress();
					created.setUserId(payload.userId());
					created.setPlanId(payload.planId());
					created.setCompletedSessions(0);
					created.setCurrentStreak(0);
					created.setWeeklyCompleted(0);
					return created;
				});

		progress.setCompletedSessions(progress.getCompletedSessions() + 1);
		progress.setCurrentStreak(streakCalculator.nextStreak(progress.getLastCompletedOn(), completedOn, progress.getCurrentStreak()));
		progress.setWeeklyCompleted(isSameWeek(progress.getLastCompletedOn(), completedOn) ? progress.getWeeklyCompleted() + 1 : 1);
		progress.setLastCompletedOn(completedOn);
		progressRepository.save(progress);

		ProcessedEvent processedEvent = new ProcessedEvent();
		processedEvent.setEventId(payload.eventId());
		processedEventRepository.save(processedEvent);
	}

	@Transactional(readOnly = true)
	public DashboardResponse dashboard(Long userId) {
		List<PlanProgress> items = progressRepository.findAllByUserId(userId);
		LocalDate today = LocalDate.now(clock);
		int totalCompleted = items.stream().mapToInt(PlanProgress::getCompletedSessions).sum();
		int activeStreak = items.stream().mapToInt(item -> currentStreakForDate(item, today)).max().orElse(0);
		int weeklyCompleted = items.stream().mapToInt(item -> weeklyCompletedForDate(item, today)).sum();
		return new DashboardResponse(totalCompleted, activeStreak, weeklyCompleted);
	}

	@Transactional(readOnly = true)
	public PlanProgressResponse planProgress(Long userId, Long planId) {
		LocalDate today = LocalDate.now(clock);
		PlanProgress progress = progressRepository.findByUserIdAndPlanId(userId, planId).orElseGet(() -> {
			PlanProgress empty = new PlanProgress();
			empty.setUserId(userId);
			empty.setPlanId(planId);
			empty.setCompletedSessions(0);
			empty.setCurrentStreak(0);
			empty.setWeeklyCompleted(0);
			return empty;
		});
		return new PlanProgressResponse(
				planId,
				progress.getCompletedSessions(),
				currentStreakForDate(progress, today),
				weeklyCompletedForDate(progress, today));
	}

	private int currentStreakForDate(PlanProgress progress, LocalDate today) {
		LocalDate lastCompletedOn = progress.getLastCompletedOn();
		if (lastCompletedOn == null) {
			return 0;
		}
		return lastCompletedOn.equals(today) || lastCompletedOn.equals(today.minusDays(1))
				? progress.getCurrentStreak()
				: 0;
	}

	private int weeklyCompletedForDate(PlanProgress progress, LocalDate today) {
		return isSameWeek(progress.getLastCompletedOn(), today) ? progress.getWeeklyCompleted() : 0;
	}

	private boolean isSameWeek(LocalDate previous, LocalDate current) {
		if (previous == null) {
			return false;
		}
		WeekFields weekFields = WeekFields.ISO;
		return previous.getYear() == current.getYear()
				&& previous.get(weekFields.weekOfWeekBasedYear()) == current.get(weekFields.weekOfWeekBasedYear());
	}
}
