package com.lottery.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduledTaskService {

    @Autowired
    private ActivityService activityService;

    @Scheduled(fixedRate = 60000)
    public void processAbstentionsTask() {
        activityService.processAbstentions();
    }
}
