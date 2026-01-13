package com.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import javax.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.model.EventEntity;

public interface EventRepository extends JpaRepository<EventEntity, Long> {
	
	 @Lock(LockModeType.PESSIMISTIC_WRITE)
	    @Query("select e from EventEntity e where e.eventId = :eventId")
	    Optional<EventEntity> findForUpdate(@Param("eventId") String eventId);

	    List<EventEntity> findByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(
	            String machineId,
	            Instant start,
	            Instant end
	    );

}
