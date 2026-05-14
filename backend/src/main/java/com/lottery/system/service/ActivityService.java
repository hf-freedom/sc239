package com.lottery.system.service;

import com.lottery.system.config.DataStore;
import com.lottery.system.model.Activity;
import com.lottery.system.model.Notification;
import com.lottery.system.model.Registration;
import com.lottery.system.model.User;
import com.lottery.system.model.dto.ActivityStatistics;
import com.lottery.system.model.enums.ActivityStatus;
import com.lottery.system.model.enums.RegistrationStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    @Autowired
    private DataStore dataStore;

    public Activity createActivity(Activity activity) {
        activity.setId(UUID.randomUUID().toString());
        activity.setCreatedAt(LocalDateTime.now());
        activity.setUpdatedAt(LocalDateTime.now());
        activity.setStatus(ActivityStatus.DRAFT);
        dataStore.activities.put(activity.getId(), activity);
        dataStore.activityRegistrationsMap.put(activity.getId(), new ArrayList<>());
        return activity;
    }

    public Activity updateActivity(String id, Activity activity) {
        Activity existing = dataStore.activities.get(id);
        if (existing == null) {
            return null;
        }
        activity.setId(id);
        activity.setCreatedAt(existing.getCreatedAt());
        activity.setUpdatedAt(LocalDateTime.now());
        activity.setStatus(existing.getStatus());
        dataStore.activities.put(id, activity);
        return activity;
    }

    public Activity startActivity(String id) {
        Activity activity = dataStore.activities.get(id);
        if (activity == null) {
            return null;
        }
        activity.setStatus(ActivityStatus.REGISTRATION_OPEN);
        activity.setUpdatedAt(LocalDateTime.now());
        return activity;
    }

    public Activity closeRegistration(String id) {
        Activity activity = dataStore.activities.get(id);
        if (activity == null) {
            return null;
        }
        activity.setStatus(ActivityStatus.REGISTRATION_CLOSED);
        activity.setUpdatedAt(LocalDateTime.now());
        return activity;
    }

    public Activity getActivity(String id) {
        return dataStore.activities.get(id);
    }

    public List<Activity> getAllActivities() {
        return new ArrayList<>(dataStore.activities.values());
    }

    public Registration register(String activityId, String userId) {
        Activity activity = dataStore.activities.get(activityId);
        User user = dataStore.users.get(userId);

        if (activity == null || user == null) {
            return null;
        }

        if (activity.getStatus() != ActivityStatus.REGISTRATION_OPEN) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getRegistrationStartTime()) || now.isAfter(activity.getRegistrationEndTime())) {
            return null;
        }

        List<String> userRegIds = dataStore.userRegistrationsMap.get(userId);
        if (userRegIds != null) {
            for (String regId : userRegIds) {
                Registration reg = dataStore.registrations.get(regId);
                if (reg != null && reg.getActivityId().equals(activityId)) {
                    Registration dupReg = new Registration();
                    dupReg.setStatus(RegistrationStatus.FAILED);
                    dupReg.setIsRisk(true);
                    dupReg.setRiskReason("重复报名");
                    return dupReg;
                }
            }
        }

        if (user.getLevel() < activity.getRequiredLevel()) {
            return null;
        }

        if (!activity.getAllowedRegions().contains(user.getRegion())) {
            return null;
        }

        if (user.getHistoryParticipationCount() > activity.getMaxHistoryParticipations()) {
            return null;
        }

        Registration registration = new Registration();
        registration.setId(UUID.randomUUID().toString());
        registration.setActivityId(activityId);
        registration.setUserId(userId);
        registration.setUsername(user.getUsername());
        registration.setUserPhone(user.getPhone());
        registration.setUserLevel(user.getLevel());
        registration.setUserRegion(user.getRegion());
        registration.setUserHistoryCount(user.getHistoryParticipationCount());
        registration.setStatus(RegistrationStatus.PENDING_LOTTERY);
        registration.setRegisteredAt(LocalDateTime.now());
        registration.setIsRisk(user.getRiskFlag());

        dataStore.registrations.put(registration.getId(), registration);
        dataStore.activityRegistrationsMap.get(activityId).add(registration.getId());

        if (!dataStore.userRegistrationsMap.containsKey(userId)) {
            dataStore.userRegistrationsMap.put(userId, new ArrayList<>());
        }
        dataStore.userRegistrationsMap.get(userId).add(registration.getId());

        return registration;
    }

    public List<Registration> performLottery(String activityId) {
        Activity activity = dataStore.activities.get(activityId);
        if (activity == null) {
            return Collections.emptyList();
        }

        List<String> regIds = dataStore.activityRegistrationsMap.get(activityId);
        if (regIds == null || regIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Registration> pendingRegs = regIds.stream()
                .map(id -> dataStore.registrations.get(id))
                .filter(r -> r != null && r.getStatus() == RegistrationStatus.PENDING_LOTTERY)
                .collect(Collectors.toList());

        Collections.shuffle(pendingRegs);

        int totalQuota = activity.getTotalQuota();
        int alternateQuota = activity.getAlternateQuota();
        List<Registration> result = new ArrayList<>();

        for (int i = 0; i < pendingRegs.size(); i++) {
            Registration reg = pendingRegs.get(i);
            reg.setLotteryRank(i + 1);
            if (i < totalQuota) {
                reg.setStatus(RegistrationStatus.WON);
                createNotification(activity, reg, "WON", "恭喜您中签！请在规定时间内确认参加。");
            } else if (i < totalQuota + alternateQuota) {
                reg.setStatus(RegistrationStatus.ALTERNATE);
                createNotification(activity, reg, "ALTERNATE", "您已进入候补名单。");
            } else {
                reg.setStatus(RegistrationStatus.FAILED);
            }
            result.add(reg);
        }

        activity.setStatus(ActivityStatus.LOTTERY_COMPLETED);
        activity.setUpdatedAt(LocalDateTime.now());

        return result;
    }

    public Registration confirmParticipation(String registrationId) {
        Registration registration = dataStore.registrations.get(registrationId);
        if (registration == null || registration.getStatus() != RegistrationStatus.WON) {
            return null;
        }

        Activity activity = dataStore.activities.get(registration.getActivityId());
        if (activity == null) {
            return null;
        }

        if (LocalDateTime.now().isAfter(activity.getConfirmDeadline())) {
            return null;
        }

        registration.setStatus(RegistrationStatus.CONFIRMED);
        registration.setConfirmedAt(LocalDateTime.now());

        User user = dataStore.users.get(registration.getUserId());
        if (user != null) {
            user.setHistoryParticipationCount(user.getHistoryParticipationCount() + 1);
        }

        createNotification(activity, registration, "CONFIRMED", "您已确认参加活动。");

        return registration;
    }

    public void processAbstentions() {
        LocalDateTime now = LocalDateTime.now();
        for (Activity activity : dataStore.activities.values()) {
            if (activity.getStatus() != ActivityStatus.LOTTERY_COMPLETED) {
                continue;
            }
            if (now.isBefore(activity.getConfirmDeadline())) {
                continue;
            }

            List<String> regIds = dataStore.activityRegistrationsMap.get(activity.getId());
            if (regIds == null) continue;

            List<Registration> wonRegs = new ArrayList<>();
            List<Registration> alternateRegs = new ArrayList<>();

            for (String regId : regIds) {
                Registration reg = dataStore.registrations.get(regId);
                if (reg == null) continue;

                if (reg.getStatus() == RegistrationStatus.WON) {
                    reg.setStatus(RegistrationStatus.ABSTAINED);
                    reg.setAbstainedAt(now);
                    createNotification(activity, reg, "ABSTAINED", "您已超时未确认，视为弃权。");
                } else if (reg.getStatus() == RegistrationStatus.ALTERNATE) {
                    alternateRegs.add(reg);
                }
            }

            int confirmedCount = 0;
            int abstainedCount = 0;
            for (String regId : regIds) {
                Registration reg = dataStore.registrations.get(regId);
                if (reg == null) continue;
                if (reg.getStatus() == RegistrationStatus.CONFIRMED) confirmedCount++;
                if (reg.getStatus() == RegistrationStatus.ABSTAINED) abstainedCount++;
            }

            int needFill = activity.getTotalQuota() - confirmedCount;
            if (needFill > 0 && !alternateRegs.isEmpty()) {
                alternateRegs.sort(Comparator.comparingInt(Registration::getLotteryRank));
                for (int i = 0; i < needFill && i < alternateRegs.size(); i++) {
                    Registration altReg = alternateRegs.get(i);
                    altReg.setStatus(RegistrationStatus.WON);
                    createNotification(activity, altReg, "ALTERNATE_PROMOTED", "您已递补获得名额，请及时确认！");
                }
                activity.setConfirmDeadline(now.plusHours(24));
            }
        }
    }

    private void createNotification(Activity activity, Registration reg, String type, String content) {
        Notification notification = new Notification();
        notification.setId(UUID.randomUUID().toString());
        notification.setActivityId(activity.getId());
        notification.setActivityName(activity.getName());
        notification.setUserId(reg.getUserId());
        notification.setUsername(reg.getUsername());
        notification.setType(type);
        notification.setContent(content);
        notification.setSent(true);
        notification.setSentAt(LocalDateTime.now());
        dataStore.notifications.put(notification.getId(), notification);
    }

    public ActivityStatistics getStatistics(String activityId) {
        Activity activity = dataStore.activities.get(activityId);
        if (activity == null) {
            return null;
        }

        ActivityStatistics stats = new ActivityStatistics();
        stats.setActivityId(activityId);
        stats.setActivityName(activity.getName());

        List<String> regIds = dataStore.activityRegistrationsMap.get(activityId);
        if (regIds == null) {
            stats.setTotalRegistrations(0);
            return stats;
        }

        int total = 0, won = 0, confirmed = 0, abstained = 0, alternate = 0, risk = 0;
        for (String regId : regIds) {
            Registration reg = dataStore.registrations.get(regId);
            if (reg == null) continue;
            total++;
            if (reg.getIsRisk()) risk++;
            switch (reg.getStatus()) {
                case WON: won++; break;
                case CONFIRMED: confirmed++; won++; break;
                case ABSTAINED: abstained++; won++; break;
                case ALTERNATE: alternate++; break;
            }
        }

        stats.setTotalRegistrations(total);
        stats.setWonCount(won);
        stats.setConfirmedCount(confirmed);
        stats.setAbstainedCount(abstained);
        stats.setAlternateCount(alternate);
        stats.setRiskCount(risk);

        return stats;
    }

    public List<Registration> getActivityRegistrations(String activityId) {
        List<String> regIds = dataStore.activityRegistrationsMap.get(activityId);
        if (regIds == null) {
            return Collections.emptyList();
        }
        return regIds.stream()
                .map(id -> dataStore.registrations.get(id))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<Notification> getNotifications(String activityId) {
        return dataStore.notifications.values().stream()
                .filter(n -> n.getActivityId().equals(activityId))
                .collect(Collectors.toList());
    }
}
