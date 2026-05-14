package com.lottery.system.controller;

import com.lottery.system.model.User;
import com.lottery.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(userService.createUser(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable String id) {
        User user = userService.getUser(id);
        return user != null ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/{id}/flag-risk")
    public ResponseEntity<User> flagUserRisk(@PathVariable String id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        User user = userService.flagUserRisk(id, reason);
        return user != null ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }
}
