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
    private final AuthenticationService auth;

    public UserController(UserService service, AuthenticationService auth) {
        this.service = service;
        this.auth = auth;
    }

    @GetMapping("/users")
    public String showUsers(Model model, HttpSession session) {
        if (!auth.isAdmin(session)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("users", service.getAllUsers());
        auth.buildNav(session, model);
        return "userList";
    }
    //NICKLAS
    @GetMapping("/users/{userId}")
    public String editUser(@PathVariable int userId, Model model, HttpSession session,
                           @RequestParam(defaultValue = "false") boolean confirm) {
        if (!auth.isAdmin(session)) {
            return "redirect:/dashboard";
        }

        User user = service.findByUserId(userId);
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("confirm", confirm);
        auth.buildNav(session, model);
        return "userEdit";
    }

    @GetMapping("/dashboard")
    public String frontpage(HttpSession session,
                            Model model){
        if(!auth.isLoggedIn(session)) {
            return "redirect:/";
        }//AVA: SENDING USER IN MODEL TO THYMELEAF TO PAGE
        Integer userId = (Integer) session.getAttribute("userId");
        User user = service.findByUserId(userId);
        model.addAttribute("user", user);
        auth.buildNav(session, model);
        return "Dashboard";
    }

   //NICKLAS
    @PostMapping("/users/{userId}/delete")
    public String deleteUser(@PathVariable int userId, HttpSession session, Model model) {
        if (!auth.isAdmin(session)) {
            return "redirect:/dashboard";
        }
        int sessionUserId = (Integer) session.getAttribute("currentUserId");

        try {
            service.deleteUser(userId, sessionUserId);
            return "redirect:/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("user", service.findByUserId(userId));
            model.addAttribute("error", e.getMessage());
            auth.buildNav(session, model);
            return "userEdit";      //KAN VI RYKKE DENNE IND I admin PAKKEN
        }
    }

    //AVA
    @GetMapping("/admin/createUser")
    public String createUser(HttpSession session,
                             Model model){
        if (!auth.isAdmin(session)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("user", new User());
        model.addAttribute("roles", Role.values());
        auth.buildNav(session, model);
        return "admin/createUser";
    }

    //AVA
    @PostMapping("admin/createUser")
    public String postCreateUser(HttpSession session,
                                 @ModelAttribute User user,
                                 Model model){
        if(!auth.isAdmin(session)) {
            return "redirect:/dashboard";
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