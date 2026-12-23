package com.smarthome.temperature;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TemperatureController {

    private static final Map<String, String> SENSOR_ID_TO_LOCATION = Map.of(
            "1", "Living Room",
            "2", "Bedroom",
            "3", "Kitchen"
    );

    private static final Map<String, String> LOCATION_TO_SENSOR_ID = Map.of(
            "Living Room", "1",
            "Bedroom", "2",
            "Kitchen", "3"
    );

    @GetMapping("/temperature")
    public TemperatureResponse getByLocation(@RequestParam(required = false) String location,
                                             @RequestParam(required = false) String sensorId) {
        if (location == null || location.isBlank()) {
            location = resolveLocationFromSensorId(sensorId);
        }
        if (sensorId == null || sensorId.isBlank()) {
            sensorId = resolveSensorIdFromLocation(location);
        }
        return buildResponse(location, sensorId);
    }

    @GetMapping("/temperature/{sensorId}")
    public TemperatureResponse getBySensorId(@PathVariable String sensorId) {
        String location = SENSOR_ID_TO_LOCATION.getOrDefault(sensorId, "Unknown");
        return buildResponse(location, sensorId);
    }

    private String resolveLocationFromSensorId(String sensorId) {
        if (sensorId == null) return "Unknown";
        return SENSOR_ID_TO_LOCATION.getOrDefault(sensorId, "Unknown");
    }

    private String resolveSensorIdFromLocation(String location) {
        if (location == null) return "0";
        return LOCATION_TO_SENSOR_ID.getOrDefault(location, "0");
    }

    private TemperatureResponse buildResponse(String location, String sensorId) {
        double value = ThreadLocalRandom.current().nextDouble(-30.0, 50.0);
        value = Math.round(value * 10.0) / 10.0;

        TemperatureResponse response = new TemperatureResponse();
        response.setValue(value);
        response.setUnit("celsius");
        response.setTimestamp(Instant.now().toString());
        response.setLocation(location);
        response.setStatus("active");
        response.setSensorId(sensorId);
        response.setSensorType("temperature");
        response.setDescription("Temperature in " + location);
        return response;
    }
}
