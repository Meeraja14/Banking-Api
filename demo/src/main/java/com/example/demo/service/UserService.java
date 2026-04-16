package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import java.util.List;
import com.example.demo.entity.Account;
import com.example.demo.repository.AccountRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    // Register User
    public User register(User user) {
        user.setStatus("PENDING");
        User savedUser = userRepository.save(user);

        // Create account automatically
        Account account = new Account();
        account.setUserId(savedUser.getId());
        account.setBalance(0.0);
        accountRepository.save(account);

        return savedUser;
    }

    // Activate User (OTP verification)
    public User activateUser(Long id) {
        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            throw new RuntimeException("User not found with id: " + id);
        }

        user.setStatus("ACTIVE");
        return userRepository.save(user);
    }

    // Find user by email (for login later)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElse(null);
    }
    
    public User login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getUserPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }

        if (!user.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("User not active");
        }

        return user;
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Account getAccount(Long userId) {
        return accountRepository.findAll()
                .stream()
                .filter(acc -> acc.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
    
    public Account deposit(Long userId, double amount) {
        Account account = accountRepository.findAll()
                .stream()
                .filter(acc -> acc.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance() + amount);
        return accountRepository.save(account);
    }
    
    
    public Account withdraw(Long userId, Double amount) {

        Account account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (amount <= 0) {
            throw new RuntimeException("Invalid amount");
        }

        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance() - amount);

        return accountRepository.save(account);
    }
    }

