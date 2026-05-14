package com.lottery.system.model;

import java.time.LocalDateTime;

public class User {
    private String id;
    private String username;
    private String phone;
    private Integer level;
    private String region;
    private Integer historyParticipationCount;
    private Boolean riskFlag;
    private LocalDateTime createdAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public Integer getHistoryParticipationCount() { return historyParticipationCount; }
    public void setHistoryParticipationCount(Integer historyParticipationCount) { this.historyParticipationCount = historyParticipationCount; }
    public Boolean getRiskFlag() { return riskFlag; }
    public void setRiskFlag(Boolean riskFlag) { this.riskFlag = riskFlag; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
