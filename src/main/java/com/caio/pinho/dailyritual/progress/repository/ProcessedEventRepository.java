package com.caio.pinho.dailyritual.progress.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.caio.pinho.dailyritual.progress.model.ProcessedEvent;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {
}
