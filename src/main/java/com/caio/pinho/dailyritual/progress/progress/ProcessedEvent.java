package com.caio.pinho.dailyritual.progress.progress;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "tb_processed_events")
public class ProcessedEvent {

	@Id
	@Column(name = "co_event_id")
	private String eventId;
}
