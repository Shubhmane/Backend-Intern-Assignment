package com.model;

import java.time.Instant;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "events")
@Setter
@Getter
public class EventEntity {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
	
	  @Column(nullable = false, updatable = false)
	    private String eventId;

	    @Column(nullable = false)
	    private Instant eventTime;

	    @Column(nullable = false)
	    private Instant receivedTime;

	    @Column(nullable = false)
	    private String machineId;

	    @Column(nullable = false)
	    private long durationMs;

	    @Column(nullable = false)
	    private int defectCount;

	    @Column(nullable = false)
	    private String payloadHash;
	    
	    @Override
	    public boolean equals(Object o) {
	        if (this == o) return true;
	        if (!(o instanceof EventEntity)) return false;
	        EventEntity that = (EventEntity) o;
	        return Objects.equals(eventId, that.eventId);
	    }

	    @Override
	    public int hashCode() {
	        return Objects.hash(eventId);
	    }
}
