package com.caio.pinho.dailyritual.progress.progress;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

@Component
public class StreakCalculator {

	public int nextStreak(LocalDate previous, LocalDate current, int currentStreak) {
		if (previous == null) {
			return 1;
		}
		long days = ChronoUnit.DAYS.between(previous, current);
		if (days == 0) {
			return currentStreak;
		}
		if (days == 1) {
			return currentStreak + 1;
		}
		return 1;
	}
}
