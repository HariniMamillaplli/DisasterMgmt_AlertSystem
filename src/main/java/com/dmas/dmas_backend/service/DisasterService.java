package com.dmas.dmas_backend.service;


import com.dmas.dmas_backend.model.DisasterAlert;
import com.dmas.dmas_backend.repository.DisasterRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DisasterService {
    
    private final DisasterRepository disasterRepository;
    
    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String weatherApiUrl;

    private final RestTemplate restTemplate;

    public DisasterService(DisasterRepository disasterRepository, RestTemplate restTemplate) {
        this.disasterRepository = disasterRepository;
        this.restTemplate = restTemplate;
    }


    
    // ****** legacy / demo method ******
    // Get mock alerts (no real API call)
    public List<DisasterAlert> fetchMockAlerts() {
        List<DisasterAlert> alerts = new ArrayList<>();
        
        // Mock Flood Alert
        DisasterAlert flood = new DisasterAlert();
        flood.setTitle("Heavy Rainfall Warning");
        flood.setDisasterType("FLOOD");
        flood.setSeverity("HIGH");
        flood.setLocation("Mumbai");
        flood.setRegion("West");
        flood.setAlertTime(LocalDateTime.now());
        flood.setVerified(false);
        flood.setActive(true);
        alerts.add(flood);
        
        // Mock Earthquake Alert
        DisasterAlert quake = new DisasterAlert();
        quake.setTitle("Earthquake Tremors");
        quake.setDisasterType("EARTHQUAKE");
        quake.setSeverity("MEDIUM");
        quake.setLocation("Delhi");
        quake.setRegion("North");
        quake.setAlertTime(LocalDateTime.now());
        quake.setVerified(false);
        quake.setActive(true);
        alerts.add(quake);
        
        return disasterRepository.saveAll(alerts);
    }

    /**
     * Fetch alerts from the OpenWeatherMap One Call API for the supplied
     * latitude/longitude.  The API returns an "alerts" array when there are
     * weather-related warnings for the area.  We convert each alert into our
     * internal entity and persist it.  Coordinates may in future be extended
     * to accept a list or be derived from the user's profile / region.
     */
    public List<DisasterAlert> fetchWeatherAlerts(double lat, double lon) {
        String url = String.format(
            "%s/onecall?lat=%f&lon=%f&appid=%s&exclude=current,minutely,hourly,daily",
            weatherApiUrl, lat, lon, apiKey
        );

        ResponseEntity<Map> resp = restTemplate.getForEntity(url, Map.class);
        Map body = resp.getBody();
        List<DisasterAlert> results = new ArrayList<>();

        if (body != null && body.containsKey("alerts")) {
            List<Map<String, Object>> alerts = (List<Map<String, Object>>) body.get("alerts");
            for (Map<String, Object> a : alerts) {
                DisasterAlert da = new DisasterAlert();
                da.setTitle((String) a.getOrDefault("event", "Unknown alert"));
                da.setDisasterType("WEATHER");
                da.setSeverity("UNKNOWN");
                da.setLocation(String.format("%f,%f", lat, lon));
                da.setRegion("External");
                da.setAlertTime(LocalDateTime.now());
                da.setVerified(false);
                da.setActive(true);
                results.add(da);
            }
        }

        return disasterRepository.saveAll(results);
    }

    /**
     * Example of pulling earthquake data from USGS.  This method hits the
     * public feed for earthquakes in the last hour and creates an alert for
     * each event of magnitude >= 4.5.
     */
    public List<DisasterAlert> fetchEarthquakeAlerts() {
        String url = "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_hour.geojson";
        Map resp = restTemplate.getForObject(url, Map.class);
        List features = (List) resp.get("features");
        List<DisasterAlert> results = new ArrayList<>();
        if (features != null) {
            for (Object fobj : features) {
                Map f = (Map) fobj;
                Map props = (Map) f.get("properties");
                double mag = props.get("mag") instanceof Number ? ((Number) props.get("mag")).doubleValue() : 0;
                if (mag >= 4.5) {
                    DisasterAlert da = new DisasterAlert();
                    da.setTitle("Earthquake m=" + mag);
                    da.setDisasterType("EARTHQUAKE");
                    da.setSeverity(mag >= 6 ? "HIGH" : "MEDIUM");
                    da.setLocation((String) props.getOrDefault("place", ""));
                    da.setRegion("Global");
                    da.setAlertTime(LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(((Number) props.get("time")).longValue()),
                        java.time.ZoneId.systemDefault()
                    ));
                    da.setVerified(false);
                    da.setActive(true);
                    results.add(da);
                }
            }
        }
        return disasterRepository.saveAll(results);
    }    
    public List<DisasterAlert> getActiveAlerts() {
        return disasterRepository.findByActiveTrue();
    }
    
    public List<DisasterAlert> getByRegion(String region) {
        return disasterRepository.findByRegion(region);
    }
    
    public DisasterAlert verifyAlert(Long id) {
        DisasterAlert alert = disasterRepository.findById(id).orElseThrow();
        alert.setVerified(true);
        return disasterRepository.save(alert);
    }
    
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", disasterRepository.count());
        stats.put("active", disasterRepository.findByActiveTrue().size());
        return stats;
    }

    // ---- testing helpers --------------------------------------------------
    /* package */ void setWeatherApiUrl(String weatherApiUrl) {
        this.weatherApiUrl = weatherApiUrl;
    }

    /* package */ void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}
    

