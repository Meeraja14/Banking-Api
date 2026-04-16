package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import com.example.demo.entity.Account;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    // Register API
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        User savedUser = userService.register(user);
        return "User registered successfully. OTP is 1234. UserId: " + savedUser.getId();
    }

    // Verify OTP API
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam Long userId, @RequestParam String otp) {

        if (!otp.equals("1234")) {
            return "Invalid OTP";
        }

        userService.activateUser(userId);
        return "User activated successfully";
    }
    
    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password) {
        userService.login(email, password);
        return "Login successful";
    }
    
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
    
    @GetMapping("/account")
    public Account getAccount(@RequestParam Long userId) {
        return userService.getAccount(userId);
    }
    
    @PostMapping("/deposit")
    public Account deposit(@RequestParam Long userId, @RequestParam double amount) {
        return userService.deposit(userId, amount);
    }
   
    @PostMapping("/withdraw")
    public Account withdraw(@RequestParam Long userId, @RequestParam double amount) {
        return userService.withdraw(userId, amount);
    }
}

