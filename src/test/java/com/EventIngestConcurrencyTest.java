package com;

import com.dto.EventRequest;
import com.repository.EventRepository;
import com.service.EventIngestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class EventIngestConcurrencyTest {

    @Autowired
    private EventIngestService ingestService;

    @Autowired
    private EventRepository repository;

    @Test
    public void concurrentIngestDoesNotCreateDuplicates() throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            tasks.add(() -> {
                ingestService.ingest(
                        java.util.Collections.singletonList(event("E-CONCURRENT")));
                return null;
            });
        }

        executor.invokeAll(tasks);
        executor.shutdown();

        assertThat(repository.findAll().size()).isEqualTo(1);
    }

    private EventRequest event(String id) {
        EventRequest r = new EventRequest();
        r.setEventId(id);
        r.setMachineId("M1");
        r.setEventTime(Instant.now());
        r.setDurationMs(1000);
        r.setDefectCount(1);
        return r;
    }
}
