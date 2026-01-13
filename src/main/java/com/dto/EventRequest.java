package com.dto;

import java.time.Instant;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EventRequest {

		@NotBlank
	    private String eventId;

	    @NotNull
	    private Instant eventTime;

	    @NotBlank
	    private String machineId;

	    private long durationMs;

	    private int defectCount;
}
