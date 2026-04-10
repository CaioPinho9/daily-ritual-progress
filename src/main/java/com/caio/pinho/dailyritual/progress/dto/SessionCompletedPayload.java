package com.caio.pinho.dailyritual.progress.dto;

import java.time.LocalDateTime;

public record SessionCompletedPayload(String eventId, Long userId, Long planId, LocalDateTime occurredAt) {
}
