package com.lottery.system.model;

import com.lottery.system.model.enums.ActivityStatus;

import java.time.LocalDateTime;
import java.util.List;

public class Activity {
    private String id;
    private String name;
    private String description;
    private LocalDateTime registrationStartTime;
    private LocalDateTime registrationEndTime;
    private LocalDateTime confirmDeadline;
    private Integer requiredLevel;
    private List<String> allowedRegions;
    private Integer maxHistoryParticipations;
    private Integer totalQuota;
    private Integer alternateQuota;
    private ActivityStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getRegistrationStartTime() { return registrationStartTime; }
    public void setRegistrationStartTime(LocalDateTime registrationStartTime) { this.registrationStartTime = registrationStartTime; }
    public LocalDateTime getRegistrationEndTime() { return registrationEndTime; }
    public void setRegistrationEndTime(LocalDateTime registrationEndTime) { this.registrationEndTime = registrationEndTime; }
    public LocalDateTime getConfirmDeadline() { return confirmDeadline; }
    public void setConfirmDeadline(LocalDateTime confirmDeadline) { this.confirmDeadline = confirmDeadline; }
    public Integer getRequiredLevel() { return requiredLevel; }
    public void setRequiredLevel(Integer requiredLevel) { this.requiredLevel = requiredLevel; }
    public List<String> getAllowedRegions() { return allowedRegions; }
    public void setAllowedRegions(List<String> allowedRegions) { this.allowedRegions = allowedRegions; }
    public Integer getMaxHistoryParticipations() { return maxHistoryParticipations; }
    public void setMaxHistoryParticipations(Integer maxHistoryParticipations) { this.maxHistoryParticipations = maxHistoryParticipations; }
    public Integer getTotalQuota() { return totalQuota; }
    public void setTotalQuota(Integer totalQuota) { this.totalQuota = totalQuota; }
    public Integer getAlternateQuota() { return alternateQuota; }
    public void setAlternateQuota(Integer alternateQuota) { this.alternateQuota = alternateQuota; }
    public ActivityStatus getStatus() { return status; }
    public void setStatus(ActivityStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
