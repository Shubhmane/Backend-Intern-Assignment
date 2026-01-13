package com.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.dto.BatchIngestResponse;
import com.dto.EventRequest;
import com.model.EventEntity;
import com.repository.EventRepository;

@Service
public class EventIngestService {

    private static final long MAX_DURATION_MS = Duration.ofHours(6).toMillis();

    private final EventRepository repository;

    public EventIngestService(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public BatchIngestResponse ingest(List<EventRequest> requests) {
        BatchIngestResponse response = new BatchIngestResponse();

        for (EventRequest req : requests) {

            String validationError = validate(req);
            if (validationError != null) {
                response.incRejected();
                response.addRejection(req.getEventId(), validationError);
                continue;
            }

            Instant now = Instant.now();
            String payloadHash = hash(req);

            Optional<EventEntity> existingOpt =
                    repository.findForUpdate(req.getEventId());

            if (!existingOpt.isPresent()) {
                EventEntity e = toEntity(req, payloadHash, now);
                repository.save(e);
                response.incAccepted();
                continue;
            }

            EventEntity existing = existingOpt.get();

            if (existing.getPayloadHash().equals(payloadHash)) {
                response.incDeduped();
                continue;
            }

            if (now.isAfter(existing.getReceivedTime())) {
                existing.setEventTime(req.getEventTime());
                existing.setReceivedTime(now);
                existing.setMachineId(req.getMachineId());
                existing.setDurationMs(req.getDurationMs());
                existing.setDefectCount(req.getDefectCount());
                existing.setPayloadHash(payloadHash);
                response.incUpdated();
            } else {
                response.incDeduped();
            }
        }

        return response;
    }

    private String validate(EventRequest req) {
        if (req.getDurationMs() < 0 || req.getDurationMs() > MAX_DURATION_MS) {
            return "INVALID_DURATION";
        }

        if (req.getEventTime().isAfter(
                Instant.now().plus(Duration.ofMinutes(15)))) {
            return "EVENT_TIME_IN_FUTURE";
        }

        return null;
    }

    private EventEntity toEntity(EventRequest req, String hash, Instant receivedTime) {
        EventEntity e = new EventEntity();
        e.setEventId(req.getEventId());
        e.setEventTime(req.getEventTime());
        e.setReceivedTime(receivedTime);
        e.setMachineId(req.getMachineId());
        e.setDurationMs(req.getDurationMs());
        e.setDefectCount(req.getDefectCount());
        e.setPayloadHash(hash);
        return e;
    }

    private String hash(EventRequest req) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String raw =
                    req.getEventId() +
                    req.getEventTime().toString() +
                    req.getMachineId() +
                    req.getDurationMs() +
                    req.getDefectCount();

            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}