package com.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dto.BatchIngestResponse;
import com.dto.EventRequest;
import com.service.EventIngestService;

@RestController
@RequestMapping("/events")
public class EventIngestController {

	@Autowired
	 private final EventIngestService ingestService;
	
	public EventIngestController(EventIngestService ingestService) {
        this.ingestService = ingestService;
    }

    @PostMapping("/batch")
    public BatchIngestResponse ingestBatch(@RequestBody @Valid List<EventRequest> events) {
        return ingestService.ingest(events);
    }
}
