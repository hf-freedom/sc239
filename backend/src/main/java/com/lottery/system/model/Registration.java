package com.lottery.system.model;

import com.lottery.system.model.enums.RegistrationStatus;

import java.time.LocalDateTime;

public class Registration {
    private String id;
    private String activityId;
    private String userId;
    private String username;
    private String userPhone;
    private Integer userLevel;
    private String userRegion;
    private Integer userHistoryCount;
    private RegistrationStatus status;
    private Integer lotteryRank;
    private LocalDateTime registeredAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime abstainedAt;
    private Boolean isRisk;
    private String riskReason;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
    public Integer getUserLevel() { return userLevel; }
    public void setUserLevel(Integer userLevel) { this.userLevel = userLevel; }
    public String getUserRegion() { return userRegion; }
    public void setUserRegion(String userRegion) { this.userRegion = userRegion; }
    public Integer getUserHistoryCount() { return userHistoryCount; }
    public void setUserHistoryCount(Integer userHistoryCount) { this.userHistoryCount = userHistoryCount; }
    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }
    public Integer getLotteryRank() { return lotteryRank; }
    public void setLotteryRank(Integer lotteryRank) { this.lotteryRank = lotteryRank; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public LocalDateTime getAbstainedAt() { return abstainedAt; }
    public void setAbstainedAt(LocalDateTime abstainedAt) { this.abstainedAt = abstainedAt; }
    public Boolean getIsRisk() { return isRisk; }
    public void setIsRisk(Boolean isRisk) { this.isRisk = isRisk; }
    public String getRiskReason() { return riskReason; }
    public void setRiskReason(String riskReason) { this.riskReason = riskReason; }
}
