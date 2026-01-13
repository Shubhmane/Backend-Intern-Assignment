package com.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.dto.StatsResponse;
import com.dto.TopDefectLineResponse;
import com.model.EventEntity;
import com.repository.EventRepository;

@Service
public class StatsService {

    private final EventRepository repository;

    public StatsService(EventRepository repository) {
        this.repository = repository;
    }

    public StatsResponse machineStats(
            String machineId,
            Instant start,
            Instant end) {

        List<EventEntity> events =
                repository.findByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(
                        machineId, start, end);

        long eventsCount = events.size();

        long defects = events.stream()
                .filter(e -> e.getDefectCount() >= 0)
                .mapToLong(EventEntity::getDefectCount)
                .sum();

        double hours =
                Duration.between(start, end).toMillis() / 3600000.0;

        double avgRate = hours > 0 ? defects / hours : 0.0;

        StatsResponse res = new StatsResponse();
        res.setMachineId(machineId);
        res.setStart(start);
        res.setEnd(end);
        res.setEventsCount(eventsCount);
        res.setDefectsCount(defects);
        res.setAvgDefectRate(avgRate);
        res.setStatus(avgRate < 2.0 ? "Healthy" : "Warning");

        return res;
    }

    public List<TopDefectLineResponse> topDefectLines(
            String factoryId,
            Instant from,
            Instant to,
            int limit) {

        List<EventEntity> events =
                repository.findAll().stream()
                        .filter(e -> !e.getEventTime().isBefore(from))
                        .filter(e -> e.getEventTime().isBefore(to))
                        .collect(Collectors.toList());

        Map<String, List<EventEntity>> byLine =
                events.stream()
                        .collect(Collectors.groupingBy(this::resolveLineId));

        List<TopDefectLineResponse> result = new ArrayList<>();

        for (Map.Entry<String, List<EventEntity>> entry : byLine.entrySet()) {

            long eventCount = entry.getValue().size();
            long defects = entry.getValue().stream()
                    .filter(e -> e.getDefectCount() >= 0)
                    .mapToLong(EventEntity::getDefectCount)
                    .sum();

            double percent =
                    eventCount == 0 ? 0.0 :
                            Math.round((defects * 10000.0 / eventCount)) / 100.0;

            result.add(new TopDefectLineResponse(
                    entry.getKey(),
                    defects,
                    eventCount,
                    percent
            ));
        }

        return result.stream()
                .sorted(Comparator.comparingLong(
                        TopDefectLineResponse::getTotalDefects).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private String resolveLineId(EventEntity e) {
        return "LINE-" + e.getMachineId();
    }
}
