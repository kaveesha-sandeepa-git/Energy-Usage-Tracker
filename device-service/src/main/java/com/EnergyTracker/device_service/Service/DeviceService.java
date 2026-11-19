package com.EnergyTracker.device_service.Service;

import com.EnergyTracker.device_service.Dto.DeviceDto;
import com.EnergyTracker.device_service.Entity.Device;
import com.EnergyTracker.device_service.Exception.DeviceNotFoundException;
import com.EnergyTracker.device_service.Repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeviceService {
    private final DeviceRepository deviceRepository;

    public DeviceDto getDeviceById(Long id) {
        Device device = deviceRepository.findById(id).orElseThrow(
                () -> new DeviceNotFoundException("Device with id " + id + " not found!")
        );

        return toDto(device);
    }

    public DeviceDto createDevice(DeviceDto deviceDto) {
        Device device = new Device();
        device.setName(deviceDto.getName());
        device.setType(deviceDto.getType());
        device.setLocation(deviceDto.getLocation());
        device.setUserId(deviceDto.getUserId());

        final Device savedDevice = deviceRepository.save(device);
        return toDto(savedDevice);

    }

    public DeviceDto updateDevice(Long id, DeviceDto deviceDto) {
        Device device = deviceRepository.findById(id).orElseThrow(
                () -> new DeviceNotFoundException("Device with id " + id + " not found!")
        );
        device.setName(deviceDto.getName());
        device.setType(deviceDto.getType());
        device.setLocation(deviceDto.getLocation());
        device.setUserId(deviceDto.getUserId());
        final Device updatedDevice = deviceRepository.save(device);
        return toDto(updatedDevice);
    }

    public void deleteDevice(Long id) {
        if(!deviceRepository.existsById(id)) {
            throw new DeviceNotFoundException("Device with id " + id + " not found!");
        }
        deviceRepository.deleteById(id);
    }

    private DeviceDto toDto(Device device) {

        DeviceDto deviceDto = new DeviceDto();
        deviceDto.setId(device.getId());
        deviceDto.setName(device.getName());
        deviceDto.setLocation(device.getLocation());
        deviceDto.setType(device.getType());
        deviceDto.setUserId(device.getUserId());
        return deviceDto;
    }


    public List<DeviceDto> getAllDevicesByUserId(Long userId) {
        List<Device> devices = deviceRepository.findAllByUserId(userId);
        return devices.stream().map(this::toDto)
                .toList();
    }
}
