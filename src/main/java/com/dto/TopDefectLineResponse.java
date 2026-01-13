package com.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TopDefectLineResponse {

	private String lineId;
	private long totalDefects;
	private long eventCount;
	private double defectsPercent;

	public TopDefectLineResponse(String lineId, long totalDefects, long eventCount, double defectsPercent) {

		this.lineId = lineId;
		this.totalDefects = totalDefects;
		this.eventCount = eventCount;
		this.defectsPercent = defectsPercent;
	}
}
