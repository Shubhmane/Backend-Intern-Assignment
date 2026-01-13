package com;

import com.dto.EventRequest;
import com.dto.StatsResponse;
import com.service.EventIngestService;
import com.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class StatsServiceTest {

    @Autowired
    private EventIngestService ingestService;

    @Autowired
    private StatsService statsService;

    @Test
    public void startInclusiveEndExclusiveWorks() {
        Instant start = Instant.now();
        Instant end = start.plusSeconds(3600);

        EventRequest inside = event("E10", start);
        EventRequest outside = event("E11", end);

        ingestService.ingest(Arrays.asList(inside, outside));

        StatsResponse stats =
                statsService.machineStats("M1", start, end);


        assertThat(stats.getEventsCount()).isEqualTo(1);
    }

    @Test
    public void healthStatusBecomesWarningWhenRateHigh() {
        Instant now = Instant.now();

        EventRequest e = event("E20", now);
        e.setDefectCount(10);

        ingestService.ingest(Arrays.asList(e));

        StatsResponse stats = statsService.machineStats(
                "M1",
                now.minusSeconds(3600),
                now.plusSeconds(3600)
        );

        assertThat(stats.getStatus()).isEqualTo("Warning");
    }

    private EventRequest event(String id, Instant time) {
        EventRequest r = new EventRequest();
        r.setEventId(id);
        r.setMachineId("M1");
        r.setEventTime(time);
        r.setDurationMs(1000);
        r.setDefectCount(1);
        return r;
    }
}
