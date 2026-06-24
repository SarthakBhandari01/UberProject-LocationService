package com.example.UberLocationService.services;

import com.example.UberLocationService.dto.DriverLocationDto;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationServiceImpl implements LocationService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final Double SEARCH_RADIUS = 5.0;
    private static final String DRIVER_GEO_OPS_KEY = "drivers";

    public LocationServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public Boolean saveDriverLocation(String driverId, Double latitude, Double longitude) {

        GeoOperations<String, String> geoOps = stringRedisTemplate.opsForGeo();

        geoOps.add(
                DRIVER_GEO_OPS_KEY,
                new RedisGeoCommands.GeoLocation<>(
                        driverId,
                        new Point(longitude, latitude) // Fixed
                )
        );

        return true;
    }

    @Override
    public List<DriverLocationDto> getNearbyDrivers(Double latitude, Double longitude) {

        GeoOperations<String, String> geoOps = stringRedisTemplate.opsForGeo();

        Point location = new Point(longitude, latitude);
        Distance radius = new Distance(SEARCH_RADIUS, Metrics.KILOMETERS);
        Circle range = new Circle(location, radius);

        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
                geoOps.radius(DRIVER_GEO_OPS_KEY, range);

        List<DriverLocationDto> drivers = new ArrayList<>();

        if (results != null) {
            for (GeoResult<RedisGeoCommands.GeoLocation<String>> result : results) {

                Point point = geoOps
                        .position(DRIVER_GEO_OPS_KEY, result.getContent().getName())
                        .get(0);

                DriverLocationDto driverLocation = DriverLocationDto.builder()
                        .driverId(result.getContent().getName())
                        .latitude(point.getY())
                        .longitude(point.getX())
                        .build();

                drivers.add(driverLocation);
            }
        }

        return drivers;
    }
}