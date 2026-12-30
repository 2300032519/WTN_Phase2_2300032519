package com.aroviax.common.event;

import org.springframework.data.jpa.repository.JpaRepository;
public interface ProcessedRepository extends JpaRepository<ProcessedEvent, String> {}
