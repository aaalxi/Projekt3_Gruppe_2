package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

//Ava
@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder=encoder;
    }

    //Ava
    public List<User> getAllUsers() {
        return repository.getAllUsers();
    }

    //Ava
    public User getByUserId(int userId) {
        return repository.getUserById(userId);
    }

    //Ava
    public User getByUsername(String username){
        return repository.findByUsername(username);
    }

    //Ava
    public void createUser(User user){
        String hashedPassword = encoder.encode(user.getPassword()).trim();
        String trimUsername = user.getUsername().trim();
        user.setUsername(trimUsername);
        user.setPassword(hashedPassword);
        repository.createUser(user);
    }

    // Nicklas
    public void deleteUser(int userId, int currentUserId) {
        // 1. The user must exist
        User user = repository.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User was not found");
        }

        // 2. You cannot delete yourself
        if (userId == currentUserId) {
            throw new IllegalArgumentException("You can't delete yourself");
        }

        // 3. The last admin cannot be deleted
        if (user.getRole() == Role.ADMIN && repository.countByRole(Role.ADMIN) <= 1) {
            throw new IllegalArgumentException("The last admin can't be deleted");
        }
        repository.deleteUser(userId);
    }

}