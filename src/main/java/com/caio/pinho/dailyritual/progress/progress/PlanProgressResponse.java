package com.caio.pinho.dailyritual.progress.progress;

public record PlanProgressResponse(Long planId, int completedSessions, int currentStreak, int weeklyCompleted) {
}
