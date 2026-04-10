package com.caio.pinho.dailyritual.progress.messaging;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.caio.pinho.dailyritual.progress.dto.SessionCompletedPayload;
import com.caio.pinho.dailyritual.progress.service.ProgressService;
import com.caio.pinho.dailyritual.shared.messaging.MessageConsumer;

@Component
@ConditionalOnProperty(prefix = "app.messaging", name = "provider", havingValue = "rabbitmq")
public class RabbitMqSessionCompletedConsumer implements MessageConsumer<String> {

	private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMqSessionCompletedConsumer.class);
	private static final Pattern TYPE_PATTERN = Pattern.compile("\"type\":\"([^\"]+)\"");
	private static final Pattern SESSION_ID_PATTERN = Pattern.compile("\"sessionId\":(\\d+)");
	private static final Pattern USER_ID_PATTERN = Pattern.compile("\"userId\":(\\d+)");
	private static final Pattern PLAN_ID_PATTERN = Pattern.compile("\"planId\":(\\d+)");
	private static final Pattern OCCURRED_AT_PATTERN = Pattern.compile("\"occurredAt\":\"([^\"]+)\"");

	private final ProgressService progressService;

	public RabbitMqSessionCompletedConsumer(ProgressService progressService) {
		this.progressService = progressService;
	}

	@RabbitListener(queues = "${app.messaging.session-events-queue:session-events}")
	@Override
	public void consume(String body) {
		if (!"SessionCompleted".equals(extract(TYPE_PATTERN, body))) {
			return;
		}

		try {
			String eventId = extract(SESSION_ID_PATTERN, body);
			String userId = extract(USER_ID_PATTERN, body);
			String planId = extract(PLAN_ID_PATTERN, body);
			String occurredAt = extract(OCCURRED_AT_PATTERN, body);
			progressService.handleCompletedEvent(new SessionCompletedPayload(
					"session-completed-" + eventId,
					Long.parseLong(userId),
					Long.parseLong(planId),
					LocalDateTime.parse(occurredAt)));
		}
		catch (DateTimeParseException | IllegalArgumentException exception) {
			LOGGER.warn("Invalid SessionCompleted message: {}", body, exception);
		}
	}

	private String extract(Pattern pattern, String body) {
		Matcher matcher = pattern.matcher(body);
		if (!matcher.find()) {
			throw new IllegalArgumentException("Missing field in message body");
		}
		return matcher.group(1);
	}
}
