package com.caio.pinho.dailyritual.progress.progress;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;

import com.caio.pinho.dailyritual.progress.dto.DashboardResponse;
import com.caio.pinho.dailyritual.progress.dto.PlanProgressResponse;
import com.caio.pinho.dailyritual.progress.dto.SessionCompletedPayload;
import com.caio.pinho.dailyritual.progress.repository.PlanProgressRepository;
import com.caio.pinho.dailyritual.progress.repository.ProcessedEventRepository;
import com.caio.pinho.dailyritual.progress.service.ProgressService;

@SpringBootTest
@ActiveProfiles("test")
class ProgressServiceTest {

	@Autowired
	private ProgressService progressService;

	@Autowired
	private PlanProgressRepository progressRepository;

	@Autowired
	private ProcessedEventRepository processedEventRepository;

	@BeforeEach
	void setUp() {
		processedEventRepository.deleteAll();
		progressRepository.deleteAll();
	}

	@Test
	void shouldIgnoreDuplicateCompletedEvents() {
		SessionCompletedPayload payload = new SessionCompletedPayload(
				"event-1",
				3L,
				9L,
				LocalDateTime.parse("2026-04-08T09:00:00"));

		progressService.handleCompletedEvent(payload);
		progressService.handleCompletedEvent(payload);

		PlanProgressResponse response = progressService.planProgress(3L, 9L);
		assertEquals(1, response.completedSessions());
		assertEquals(1, response.currentStreak());
		assertEquals(1, response.weeklyCompleted());
	}

	@Test
	void shouldAggregateDashboardValuesAcrossPlans() {
		progressService.handleCompletedEvent(new SessionCompletedPayload(
				"event-2",
				3L,
				9L,
				LocalDateTime.parse("2026-04-08T09:00:00")));
		progressService.handleCompletedEvent(new SessionCompletedPayload(
				"event-3",
				3L,
				10L,
				LocalDateTime.parse("2026-04-09T09:00:00")));

		DashboardResponse dashboard = progressService.dashboard(3L);
		assertEquals(2, dashboard.totalCompleted());
		assertEquals(1, dashboard.activeStreak());
		assertEquals(2, dashboard.weeklyCompleted());
	}

	@Test
	void shouldResetStaleDashboardCountersWhenLastCompletionIsOutsideCurrentWeek() {
		progressService.handleCompletedEvent(new SessionCompletedPayload(
				"event-4",
				3L,
				11L,
				LocalDateTime.parse("2026-04-01T09:00:00")));

		DashboardResponse dashboard = progressService.dashboard(3L);
		PlanProgressResponse planProgress = progressService.planProgress(3L, 11L);

		assertEquals(1, dashboard.totalCompleted());
		assertEquals(0, dashboard.activeStreak());
		assertEquals(0, dashboard.weeklyCompleted());
		assertEquals(0, planProgress.currentStreak());
		assertEquals(0, planProgress.weeklyCompleted());
	}

	@TestConfiguration
	static class TestConfig {

		@Bean
		@Primary
		Clock testClock() {
			return Clock.fixed(Instant.parse("2026-04-08T12:00:00Z"), ZoneOffset.UTC);
		}
	}
}
