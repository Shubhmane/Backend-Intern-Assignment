package com.dto;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class StatsResponse {

	private String machineId;
	private Instant start;
	private Instant end;
	private long eventsCount;
	private long defectsCount;
	private double avgDefectRate;
	private String status;
}
