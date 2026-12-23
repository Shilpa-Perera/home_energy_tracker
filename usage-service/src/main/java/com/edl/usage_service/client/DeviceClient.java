package com.edl.usage_service.client;

import com.edl.usage_service.dto.DeviceDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class DeviceClient {

    private final RestClient restClient;

    public DeviceClient(@Value("${device.service.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    public DeviceDto getDeviceById(Long deviceId) {
        return restClient.get()
                .uri("/{deviceId}", deviceId)
                .retrieve()
                .body(DeviceDto.class);
    }

    public List<DeviceDto> getAllDevicesForUser(Long userId) {
        DeviceDto[] devices = restClient.get()
                .uri("/user/{userId}", userId)
                .retrieve()
                .body(DeviceDto[].class);
        return devices == null ? List.of() : List.of(devices);
    }


}