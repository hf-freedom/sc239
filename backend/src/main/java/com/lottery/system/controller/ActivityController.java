package com.lottery.system.controller;

import com.lottery.system.model.Activity;
import com.lottery.system.model.Notification;
import com.lottery.system.model.Registration;
import com.lottery.system.model.dto.ActivityStatistics;
import com.lottery.system.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin(origins = "*")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @PostMapping
    public ResponseEntity<Activity> createActivity(@RequestBody Activity activity) {
        return ResponseEntity.ok(activityService.createActivity(activity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Activity> updateActivity(@PathVariable String id, @RequestBody Activity activity) {
        Activity updated = activityService.updateActivity(id, activity);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Activity> startActivity(@PathVariable String id) {
        Activity activity = activityService.startActivity(id);
        return activity != null ? ResponseEntity.ok(activity) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<Activity> closeRegistration(@PathVariable String id) {
        Activity activity = activityService.closeRegistration(id);
        return activity != null ? ResponseEntity.ok(activity) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Activity> getActivity(@PathVariable String id) {
        Activity activity = activityService.getActivity(id);
        return activity != null ? ResponseEntity.ok(activity) : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<Activity>> getAllActivities() {
        return ResponseEntity.ok(activityService.getAllActivities());
    }

    @PostMapping("/{activityId}/register")
    public ResponseEntity<Registration> register(@PathVariable String activityId, @RequestBody Map<String, String> body) {
        String userId = body.get("userId");
        Registration registration = activityService.register(activityId, userId);
        return registration != null ? ResponseEntity.ok(registration) : ResponseEntity.badRequest().build();
    }

    @PostMapping("/{activityId}/lottery")
    public ResponseEntity<List<Registration>> performLottery(@PathVariable String activityId) {
        return ResponseEntity.ok(activityService.performLottery(activityId));
    }

    @PostMapping("/registrations/{registrationId}/confirm")
    public ResponseEntity<Registration> confirmParticipation(@PathVariable String registrationId) {
        Registration registration = activityService.confirmParticipation(registrationId);
        return registration != null ? ResponseEntity.ok(registration) : ResponseEntity.badRequest().build();
    }

    @GetMapping("/{activityId}/statistics")
    public ResponseEntity<ActivityStatistics> getStatistics(@PathVariable String activityId) {
        ActivityStatistics stats = activityService.getStatistics(activityId);
        return stats != null ? ResponseEntity.ok(stats) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{activityId}/registrations")
    public ResponseEntity<List<Registration>> getActivityRegistrations(@PathVariable String activityId) {
        return ResponseEntity.ok(activityService.getActivityRegistrations(activityId));
    }

    @GetMapping("/{activityId}/notifications")
    public ResponseEntity<List<Notification>> getNotifications(@PathVariable String activityId) {
        return ResponseEntity.ok(activityService.getNotifications(activityId));
    }

    @PostMapping("/process-abstentions")
    public ResponseEntity<Void> processAbstentions() {
        activityService.processAbstentions();
        return ResponseEntity.ok().build();
    }
}
