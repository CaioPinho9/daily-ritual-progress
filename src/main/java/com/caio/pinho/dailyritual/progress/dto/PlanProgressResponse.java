package com.caio.pinho.dailyritual.progress.dto;

public record PlanProgressResponse(Long planId, int completedSessions, int currentStreak, int weeklyCompleted) {
}
