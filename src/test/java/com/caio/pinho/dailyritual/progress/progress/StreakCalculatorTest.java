package com.caio.pinho.dailyritual.progress.progress;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.caio.pinho.dailyritual.progress.service.StreakCalculator;

class StreakCalculatorTest {

	private final StreakCalculator streakCalculator = new StreakCalculator();

	@Test
	void shouldIncrementForConsecutiveDays() {
		assertEquals(4, streakCalculator.nextStreak(LocalDate.parse("2026-04-07"), LocalDate.parse("2026-04-08"), 3));
	}

	@Test
	void shouldResetWhenGapIsGreaterThanOneDay() {
		assertEquals(1, streakCalculator.nextStreak(LocalDate.parse("2026-04-05"), LocalDate.parse("2026-04-08"), 5));
	}
}
