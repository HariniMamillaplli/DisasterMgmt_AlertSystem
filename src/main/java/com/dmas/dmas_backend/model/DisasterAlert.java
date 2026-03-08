package com.dmas.dmas_backend.model;

   
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class DisasterAlert {
    @Id @GeneratedValue
    private Long id;
    private String title;
    private String disasterType;  // FLOOD, EARTHQUAKE, CYCLONE
    private String severity;       // LOW, MEDIUM, HIGH
    private String location;
    private String region;
    private LocalDateTime alertTime;
    private boolean verified;
    private boolean active;
    
    // Getters and Setters (Right-click → Generate)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDisasterType() { return disasterType; }
    public void setDisasterType(String disasterType) { this.disasterType = disasterType; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public LocalDateTime getAlertTime() { return alertTime; }
    public void setAlertTime(LocalDateTime alertTime) { this.alertTime = alertTime; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
    
    

