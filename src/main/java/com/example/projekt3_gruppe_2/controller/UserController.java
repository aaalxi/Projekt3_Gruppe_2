package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/users")
    public String showUsers(Model model) {
        model.addAttribute("users", service.getAllUsers());
        return "UserList";
    }

    @GetMapping("/users/{userId}")
    public String showUser(@PathVariable int userId, Model model) {
        User user = service.getUserById(userId);
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        return "UserEdit";
    }

    @PostMapping("/users/{userId}/delete")
    public String deleteUser(@PathVariable int userId, HttpSession session, Model model) {
        // Indtil login findes, er der ingen bruger i sessionen, så vi bruger 0
        Integer sessionUserId = (Integer) session.getAttribute("currentUserId");
        int currentUserId = (sessionUserId != null) ? sessionUserId : 0;

        try {
            service.deleteUser(userId, currentUserId);
            return "redirect:/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("user", service.getUserById(userId));
            model.addAttribute("error", e.getMessage());
            return "UserEdit";
        }
    }

    //AVA: ADMIN PAGES
    @GetMapping("/admin/createUser")
    public String createUser(){
        return "admin/createUser";
    }


}