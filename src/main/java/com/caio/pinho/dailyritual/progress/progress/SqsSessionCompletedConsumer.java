package com.caio.pinho.dailyritual.progress.progress;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

@Component
public class SqsSessionCompletedConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(SqsSessionCompletedConsumer.class);
	private static final Pattern TYPE_PATTERN = Pattern.compile("\"type\":\"([^\"]+)\"");
	private static final Pattern SESSION_ID_PATTERN = Pattern.compile("\"sessionId\":(\\d+)");
	private static final Pattern USER_ID_PATTERN = Pattern.compile("\"userId\":(\\d+)");
	private static final Pattern PLAN_ID_PATTERN = Pattern.compile("\"planId\":(\\d+)");
	private static final Pattern OCCURRED_AT_PATTERN = Pattern.compile("\"occurredAt\":\"([^\"]+)\"");

	private final SqsClient sqsClient;
	private final ProgressService progressService;
	private final String queueUrl;

	public SqsSessionCompletedConsumer(
			SqsClient sqsClient,
			ProgressService progressService,
			@Value("${app.sqs.session-events-queue-url:http://localhost:4566/000000000000/session-events}") String queueUrl) {
		this.sqsClient = sqsClient;
		this.progressService = progressService;
		this.queueUrl = queueUrl;
	}

	@Scheduled(fixedDelay = 5000)
	public void poll() {
		try {
			for (Message message : sqsClient.receiveMessage(
					ReceiveMessageRequest.builder().queueUrl(queueUrl).maxNumberOfMessages(10).waitTimeSeconds(1).build()).messages()) {
				process(message);
			}
		}
		catch (Exception exception) {
			LOGGER.debug("Skipping SQS poll for progress consumer", exception);
		}
	}

	private void process(Message message) {
		String body = message.body();
		if (!"SessionCompleted".equals(extract(TYPE_PATTERN, body))) {
			delete(message);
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
			delete(message);
		}
		catch (DateTimeParseException | IllegalArgumentException exception) {
			LOGGER.warn("Invalid SessionCompleted message: {}", body, exception);
			delete(message);
		}
	}

	private void delete(Message message) {
		sqsClient.deleteMessage(DeleteMessageRequest.builder().queueUrl(queueUrl).receiptHandle(message.receiptHandle()).build());
	}

	private String extract(Pattern pattern, String body) {
		Matcher matcher = pattern.matcher(body);
		if (!matcher.find()) {
			throw new IllegalArgumentException("Missing field in message body");
		}
		return matcher.group(1);
	}
}
