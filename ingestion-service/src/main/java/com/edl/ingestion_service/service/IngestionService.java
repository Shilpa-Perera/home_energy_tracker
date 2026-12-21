package com.edl.ingestion_service.service;

import com.edl.ingestion_service.controller.IngestionController;
import com.edl.ingestion_service.dto.EnergyUsageDto;
import com.edl.kafka.event.EnergyUsageEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class IngestionService {

    private final KafkaTemplate<String , EnergyUsageEvent> kafkaTemplate;

    public IngestionService(KafkaTemplate<String, EnergyUsageEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void ingestData(EnergyUsageDto energyUsageDto){
            EnergyUsageEvent event = EnergyUsageEvent.builder()
                    .deviceId(energyUsageDto.deviceId())
                    .energyConsumed(energyUsageDto.energyConsumed())
                    .timestamp(energyUsageDto.timestamp())
                    .build();

            kafkaTemplate.send("energy-usage", event);
            log.info("Ingested Energy Usage Event: {}", event);
    }

}
