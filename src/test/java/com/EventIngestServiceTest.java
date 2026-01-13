package com;

import com.dto.BatchIngestResponse;
import com.dto.EventRequest;
import com.repository.EventRepository;
import com.service.EventIngestService;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class EventIngestServiceTest {

    @Autowired
    private EventIngestService ingestService;

    @Autowired
    private EventRepository repository;

    @Test
    public void identicalEventIsDeduped() {
        EventRequest req = validEvent("E1");

        ingestService.ingest(Collections.singletonList(req));
        ingestService.ingest(Collections.singletonList(req));

        assertThat(repository.findAll().size()).isEqualTo(1);
    }

    @Test
    public void invalidDurationIsRejected() {
        EventRequest req = validEvent("E2");
        req.setDurationMs(-10);

        BatchIngestResponse response =
                ingestService.ingest(Collections.singletonList(req));


        assertThat(response.getRejected()).isEqualTo(1);
        assertThat(repository.findAll().size()).isEqualTo(0);
    }

    @Test
    public void futureEventTimeIsRejected() {
        EventRequest req = validEvent("E3");
        req.setEventTime(Instant.now().plusSeconds(3600));

        BatchIngestResponse response =
                ingestService.ingest(Collections.singletonList(req));


        assertThat(response.getRejected()).isEqualTo(1);
    }

    @Test
    public void defectMinusOneIsStored() {
        EventRequest req = validEvent("E4");
        req.setDefectCount(-1);

        ingestService.ingest(Collections.singletonList(req));

        assertThat(repository.findAll().get(0).getDefectCount()).isEqualTo(-1);
    }

    private EventRequest validEvent(String id) {
        EventRequest r = new EventRequest();
        r.setEventId(id);
        r.setMachineId("M1");
        r.setEventTime(Instant.now());
        r.setDurationMs(1000);
        r.setDefectCount(1);
        return r;
    }
}
