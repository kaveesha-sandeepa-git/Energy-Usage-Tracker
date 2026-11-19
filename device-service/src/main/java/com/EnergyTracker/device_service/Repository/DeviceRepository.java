package com.EnergyTracker.device_service.Repository;

import com.EnergyTracker.device_service.Entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device,Long> {
    List<Device> findAllByUserId(Long userId);

}
