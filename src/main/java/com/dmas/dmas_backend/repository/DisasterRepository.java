package com.dmas.dmas_backend.repository;


import com.dmas.dmas_backend.model.DisasterAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DisasterRepository extends JpaRepository<DisasterAlert, Long> {
    List<DisasterAlert> findByActiveTrue();
    List<DisasterAlert> findByRegion(String region);
    List<DisasterAlert> findByDisasterType(String type);
}
    
