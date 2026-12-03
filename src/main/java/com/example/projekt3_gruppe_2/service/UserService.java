package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public ArrayList<User> getAllUsers() {
        return userRepository.getAllUsers();
    }

    public User getUserById(int userId) {
        return userRepository.getUserById(userId);
    }

    public void deleteUser(int userId, int currentUserId) {
        // 1. The user must exist
        User user = userRepository.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User was not found");
        }

        // 2. You cannot delete yourself
        if (userId == currentUserId) {
            throw new IllegalArgumentException("You can't delete yourself");
        }

        // 3. The last admin cannot be deleted
        if (user.getRole() == Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new IllegalArgumentException("The last admin can't be deleted");
        }

        userRepository.deleteUser(userId);
    }

}