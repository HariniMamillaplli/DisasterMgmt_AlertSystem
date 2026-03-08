package com.dmas.dmas_backend.controller;

import com.dmas.dmas_backend.model.DisasterAlert;
import com.dmas.dmas_backend.service.DisasterService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.*;

@RestController
@RequestMapping("/api/disasters")
@CrossOrigin(origins = "*")
public class DisasterController {
    
    private final DisasterService disasterService;
    
    public DisasterController(DisasterService disasterService) {
        this.disasterService = disasterService;
    }
    
    @PostMapping("/fetch")
    public ResponseEntity<?> fetchAlerts() {
        // keep existing mock behaviour for backward compatibility
        List<DisasterAlert> alerts = disasterService.fetchMockAlerts();
        return ResponseEntity.ok(Map.of(
            "message", "Alerts fetched",
            "count", alerts.size()
        ));
    }

    /**
     * Trigger a real-time weather alert pull.  lat/lon required as query params.
     * Example: /api/disasters/fetch/weather?lat=19.0&lon=72.8
     */
    @PostMapping("/fetch/weather")
    public ResponseEntity<?> fetchWeather(@RequestParam double lat, @RequestParam double lon) {
        List<DisasterAlert> alerts = disasterService.fetchWeatherAlerts(lat, lon);
        return ResponseEntity.ok(Map.of(
            "message", "Weather alerts fetched",
            "count", alerts.size()
        ));
    }

    /**
     * Pull recent significant earthquakes from external USGS feed.
     */
    @PostMapping("/fetch/earthquake")
    public ResponseEntity<?> fetchEarthquake() {
        List<DisasterAlert> alerts = disasterService.fetchEarthquakeAlerts();
        return ResponseEntity.ok(Map.of(
            "message", "Earthquake alerts fetched",
            "count", alerts.size()
        ));
    }
    
    @GetMapping("/active")
    public List<DisasterAlert> getActive() {
        return disasterService.getActiveAlerts();
    }
    
    @GetMapping("/region/{region}")
    public List<DisasterAlert> getByRegion(@PathVariable String region) {
        return disasterService.getByRegion(region);
    }
    
    @PutMapping("/verify/{id}")
    public DisasterAlert verify(@PathVariable Long id) {
        return disasterService.verifyAlert(id);
    }
    
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        return disasterService.getStats();
    }
}
    

