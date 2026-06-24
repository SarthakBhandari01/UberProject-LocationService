package com.example.UberLocationService.services;

import com.example.UberLocationService.dto.DriverLocationDto;
import org.springframework.stereotype.Service;

import java.util.List;


public interface LocationService {
    Boolean saveDriverLocation(String driverId, Double latitude, Double longitude);

    List<DriverLocationDto> getNearbyDrivers(Double latitude, Double longitude);
}
