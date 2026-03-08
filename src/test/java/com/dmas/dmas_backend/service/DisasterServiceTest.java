package com.dmas.dmas_backend.service;

import com.dmas.dmas_backend.model.DisasterAlert;
import com.dmas.dmas_backend.repository.DisasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class DisasterServiceTest {
    private DisasterRepository repo;
    private RestTemplate rest;
    private DisasterService service;

    @BeforeEach
    void setup() {
        repo = mock(DisasterRepository.class);
        rest = mock(RestTemplate.class);
        service = new DisasterService(repo, rest);
        // use known values for properties
        service.setWeatherApiUrl("https://api.openweathermap.org/data/2.5");
        service.setApiKey("a50d6701225b3e3362f59d8eb2f94caf");
    }

    @Test
    void fetchWeatherAlertsNoAlertsShouldSaveEmptyList() {
        Map<String, Object> empty = new HashMap<>();
        when(rest.getForEntity(anyString(), eq(Map.class)))
            .thenReturn(new ResponseEntity<>(empty, HttpStatus.OK));
        when(repo.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));

        List<DisasterAlert> result = service.fetchWeatherAlerts(1.0, 2.0);
        assertThat(result).isEmpty();
        verify(repo).saveAll(Collections.emptyList());
    }
}
