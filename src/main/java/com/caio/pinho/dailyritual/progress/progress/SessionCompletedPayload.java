package com.caio.pinho.dailyritual.progress.progress;

import java.time.LocalDateTime;

public record SessionCompletedPayload(String eventId, Long userId, Long planId, LocalDateTime occurredAt) {
}
