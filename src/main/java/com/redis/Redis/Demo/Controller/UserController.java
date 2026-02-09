package com.redis.Redis.Demo.Controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.redis.Redis.Demo.dao.UserDao;
import com.redis.Redis.Demo.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserDao userDao;

    // Save user
    @PostMapping
    public User saveUser(@RequestBody User user) throws JsonProcessingException {
        return userDao.save(user);
    }

    // Get user by ID
    @GetMapping("/{id}")
    public User getUser(@PathVariable("id") String userId) {
        return userDao.gerUser(userId);
    }

    // Get all users
    @GetMapping
    public Map<Object, Object> getAllUsers() {
        return userDao.findAll();
    }

    // Delete user
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable("id") String userId) {
        userDao.delete(userId);
        return "User with ID " + userId + " deleted.";
    }
}
