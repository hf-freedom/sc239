package com.lottery.system.model.dto;

public class ActivityStatistics {
    private String activityId;
    private String activityName;
    private Integer totalRegistrations;
    private Integer wonCount;
    private Integer confirmedCount;
    private Integer abstainedCount;
    private Integer alternateCount;
    private Integer riskCount;

    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }
    public Integer getTotalRegistrations() { return totalRegistrations; }
    public void setTotalRegistrations(Integer totalRegistrations) { this.totalRegistrations = totalRegistrations; }
    public Integer getWonCount() { return wonCount; }
    public void setWonCount(Integer wonCount) { this.wonCount = wonCount; }
    public Integer getConfirmedCount() { return confirmedCount; }
    public void setConfirmedCount(Integer confirmedCount) { this.confirmedCount = confirmedCount; }
    public Integer getAbstainedCount() { return abstainedCount; }
    public void setAbstainedCount(Integer abstainedCount) { this.abstainedCount = abstainedCount; }
    public Integer getAlternateCount() { return alternateCount; }
    public void setAlternateCount(Integer alternateCount) { this.alternateCount = alternateCount; }
    public Integer getRiskCount() { return riskCount; }
    public void setRiskCount(Integer riskCount) { this.riskCount = riskCount; }
}
