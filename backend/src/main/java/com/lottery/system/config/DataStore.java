package com.lottery.system.config;

import com.lottery.system.model.Activity;
import com.lottery.system.model.Notification;
import com.lottery.system.model.Registration;
import com.lottery.system.model.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {
    public final Map<String, Activity> activities = new ConcurrentHashMap<>();
    public final Map<String, User> users = new ConcurrentHashMap<>();
    public final Map<String, Registration> registrations = new ConcurrentHashMap<>();
    public final Map<String, Notification> notifications = new ConcurrentHashMap<>();
    public final Map<String, List<String>> activityRegistrationsMap = new ConcurrentHashMap<>();
    public final Map<String, List<String>> userRegistrationsMap = new ConcurrentHashMap<>();
}
