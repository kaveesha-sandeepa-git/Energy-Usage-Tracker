package com.EnergyTracker.alert_service.Repository;

import com.EnergyTracker.alert_service.Entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;


public interface AlertRepository extends JpaRepository<Alert, Long> {

}
