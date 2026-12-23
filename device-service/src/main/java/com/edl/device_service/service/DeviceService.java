package com.edl.device_service.service;

import com.edl.device_service.dto.DeviceDto;
import com.edl.device_service.entity.Device;
import com.edl.device_service.exception.DeviceNotFoundException;
import com.edl.device_service.repository.DeviceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository){
        this.deviceRepository = deviceRepository;
    }

    public DeviceDto getDeviceById(Long id){
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException("Device Not Found with id " + id));
        return mapToDto(device);
    }

    public DeviceDto createDevice(DeviceDto deviceDto){
        Device device = Device.builder()
                .name(deviceDto.getName())
                .type(deviceDto.getType())
                .location(deviceDto.getLocation())
                .userId(deviceDto.getUserId())
                .build();

        Device savedDevice = deviceRepository.save(device);
        return mapToDto(savedDevice);
    }

    public DeviceDto updateDeviceById(Long id , DeviceDto deviceDto){
        Device currentDevice = deviceRepository.findById(id)
                .orElseThrow( () -> new IllegalArgumentException(""));
        currentDevice.setName(deviceDto.getName());
        currentDevice.setType(deviceDto.getType());
        currentDevice.setLocation(deviceDto.getLocation());
        currentDevice.setUserId(deviceDto.getUserId());

        final Device updatedDevice = deviceRepository.save(currentDevice);
        return mapToDto(updatedDevice);
    }

    public void deleteDeviceById(Long id){
        if(!deviceRepository.existsById(id)){
            throw new IllegalArgumentException("Device not found with id " + id);
        }
        deviceRepository.deleteById(id);
    }
    public List<DeviceDto> getAllDevicesByUserId(Long userId) {
        List<Device> devices = deviceRepository.findAllByUserId(userId);
        return devices.stream()
                .map(this::mapToDto)
                .toList();
    }

    private DeviceDto mapToDto(Device device) {
        DeviceDto dto = new DeviceDto();
        dto.setId(device.getId());
        dto.setName(device.getName());
        dto.setType(device.getType());
        dto.setLocation(device.getLocation());
        dto.setUserId(device.getUserId());
        return dto;
    }

}
