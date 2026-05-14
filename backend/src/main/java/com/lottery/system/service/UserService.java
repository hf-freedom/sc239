package com.lottery.system.service;

import com.lottery.system.config.DataStore;
import com.lottery.system.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private DataStore dataStore;

    public User createUser(User user) {
        user.setId(UUID.randomUUID().toString());
        user.setCreatedAt(LocalDateTime.now());
        if (user.getRiskFlag() == null) {
            user.setRiskFlag(false);
        }
        if (user.getHistoryParticipationCount() == null) {
            user.setHistoryParticipationCount(0);
        }
        dataStore.users.put(user.getId(), user);
        dataStore.userRegistrationsMap.put(user.getId(), new ArrayList<>());
        return user;
    }

    public User getUser(String id) {
        return dataStore.users.get(id);
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(dataStore.users.values());
    }

    public User flagUserRisk(String userId, String reason) {
        User user = dataStore.users.get(userId);
        if (user != null) {
            user.setRiskFlag(true);
        }
        return user;
    }
}
