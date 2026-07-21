package com.example.UberLocationService.controllers;

import com.example.UberLocationService.dto.DriverLocationDto;
import com.example.UberLocationService.dto.NearbyDriversRequestDto;
import com.example.UberLocationService.dto.SaveDriverLocationRequestDto;
import com.example.UberLocationService.services.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/location")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping("/drivers")
    public ResponseEntity<Boolean> saveDriverLocation(@RequestBody SaveDriverLocationRequestDto request) {
        try {
            Boolean response = locationService.saveDriverLocation(
                    request.getDriverId(),
                    request.getLatitude(),
                    request.getLongitude()
                    );
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/nearby/drivers")
    public ResponseEntity<List<DriverLocationDto>> getNearbyDrivers(@RequestBody NearbyDriversRequestDto request){
            try{
                List<DriverLocationDto> response = locationService.getNearbyDrivers(
                        request.getLatitude(),
                        request.getLongitude()
                );
                return new ResponseEntity<>(response, HttpStatus.OK);
            }catch (Exception e){
                return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
            }
    }
}
