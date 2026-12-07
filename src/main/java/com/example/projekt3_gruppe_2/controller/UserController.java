package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {
    private final UserService service;
    private final AuthenticationService authenticationService;

    public UserController(UserService service, AuthenticationService authenticationService) {
        this.service = service;
        this.authenticationService = authenticationService;
    }

    @GetMapping("/users")
    public String showUsers(Model model, HttpSession session) {
        if (!authenticationService.isAdmin(session)) {
            return "redirect:/a";
        }
        model.addAttribute("users", service.getAllUsers());
        return "userList";
    }
    //NICKLAS
    @GetMapping("/users/{userId}")
    public String editUser(@PathVariable int userId, Model model, HttpSession session,
                           @RequestParam(defaultValue = "false") boolean confirm) {
        if (!authenticationService.isAdmin(session)) {
            return "redirect:/a";
        }

        User user = service.findByUserId(userId);
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("confirm", confirm);
        return "userEdit";
    }

    @GetMapping("/a")
    public String frontpage(HttpSession session,
                            Model model){
        if(!authenticationService.isLoggedIn(session)) {
            return "redirect:/";
        }                                   //AVA: SENDING USER IN MODEL TO THYMELEAF TO PAGE

        Integer userId = (Integer) session.getAttribute("userId");

        User user = service.findByUserId(userId);
        model.addAttribute("user", user);
        return "/a";
    }

   //NICKLAS
    @PostMapping("/users/{userId}/delete")
    public String deleteUser(@PathVariable int userId, HttpSession session, Model model) {
        int sessionUserId = (Integer) session.getAttribute("currentUserId");
        if (!authenticationService.isAdmin(session)) {
            return "redirect:/a";
        }

        try {
            service.deleteUser(userId, sessionUserId);
            return "redirect:/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("user", service.findByUserId(userId));
            model.addAttribute("error", e.getMessage());
            return "userEdit";      //KAN VI RYKKE DENNE IND I admin PAKKEN
        }
    }

    //AVA
    @GetMapping("/admin/createUser")
    public String createUser(HttpSession session,
                             Model model){
        if (!authenticationService.isAdmin(session)) {
            return "redirect:/a";
        }
        model.addAttribute("user", new User());
        model.addAttribute("roles", Role.values());
        return "admin/createUser";
    }

    //AVA
    @PostMapping("admin/createUser")
    public String postCreateUser(HttpSession session,
                                 @ModelAttribute User user,
                                 Model model){
        if(!authenticationService.isAdmin(session)) {
            return "redirect:/a";
        }
        if(service.findByUsername(user.getUsername()) !=null){
            model.addAttribute("error", "Username already exists");
            model.addAttribute("roles", Role.values());
            return "admin/createUser";
        }
        service.createUser(user);
        return "redirect:/users";
    }

}