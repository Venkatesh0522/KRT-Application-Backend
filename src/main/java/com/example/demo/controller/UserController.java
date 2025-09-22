package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173") // 👈 Allow React frontend
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ➕ Create user
    @PostMapping
    public User createUser(@RequestBody User user) {
        if (user.getJoinDate() == null) {
            user.setJoinDate(LocalDate.now()); // default current date
        }
        user.setPassword(passwordEncoder.encode(user.getPassword())); // encrypt password
        return userRepository.save(user);
    }

    // 📋 Get all users
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 🔎 Get user by ID
    @GetMapping("/{id}")
    public Optional<User> getUserById(@PathVariable int id) {
        return userRepository.findById(id);
    }

    // ✏️ Update user
    @PutMapping("/{id}")
    public User updateUser(@PathVariable int id, @RequestBody User updatedUser) {
        return userRepository.findById(id).map(user -> {
            user.setUsername(updatedUser.getUsername());

            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }

            user.setRole(updatedUser.getRole());
            user.setName(updatedUser.getName());
            user.setGender(updatedUser.getGender());
            user.setMobile(updatedUser.getMobile());
            user.setJoinDate(updatedUser.getJoinDate());
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found with id " + id));
    }

    // 🗑️ Delete user
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable int id) {
        userRepository.deleteById(id);
    }

    // 📋 Get all staff only
    @GetMapping("/staff")
    public List<User> getAllStaff() {
        return userRepository.findByRoleIgnoreCase("STAFF");
    }

}
