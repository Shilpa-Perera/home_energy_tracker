package com.edl.ingestion_service.simulation;

import com.edl.ingestion_service.dto.EnergyUsageDto;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Slf4j
public class ParallelDataSimulator implements CommandLineRunner {
    private final RestClient restClient = RestClient.create();   // thread-safe, share it
    private ExecutorService executorService;

    @Value("${simulation.parallel-threads}")
    private int parallelThreads;

    @Value("${simulation.requests-per-interval}")
    private int requestsPerInterval;

    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    @Override
    public void run(String... args) {
        executorService = Executors.newFixedThreadPool(parallelThreads);
        log.info("ParallelDataSimulator started with {} threads", parallelThreads);
    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData() {
        if (executorService == null) return;   // scheduler fired before run()

        int batchSize = requestsPerInterval / parallelThreads;
        int remainder = requestsPerInterval % parallelThreads;

        for (int i = 0; i < parallelThreads; i++) {
            int requestsForThread = batchSize + (i < remainder ? 1 : 0);
            executorService.submit(() -> {
                for (int j = 0; j < requestsForThread; j++) {
                    sendOne();
                }
            });
        }
    }

    private void sendOne() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        EnergyUsageDto dto = EnergyUsageDto.builder()
                .deviceId(random.nextLong(1, 200))
                .energyConsumed(Math.round(random.nextDouble(0.0, 2.0) * 100.0) / 100.0)
                .timestamp(Instant.now())
                .build();
        try {
            restClient.post()
                    .uri(ingestionEndpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Sent mock data: {}", dto);
        } catch (RestClientException e) {
            log.error("Failed to send data: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void shutdown() {
        if (executorService != null) executorService.shutdown();
        log.info("ParallelDataSimulator shut down.");
    }
}
