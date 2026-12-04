package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

                                                // TRUE FOR ALL USERS
    @GetMapping("/users")
    public String showUsers(Model model) {
        model.addAttribute("users", service.getAllUsers());
        return "userList";
    }
    //NICKLAS
    @GetMapping("/users/{userId}")
    public String showUser(@PathVariable int userId, Model model) {
        User user = service.findByUserId(userId);
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        return "userEdit";
    }

    //AVA: TEMP 'FRONT PAGE'
    @GetMapping("/a")
    public String frontpage(HttpSession session,
                            Model model){
        Integer userId = (Integer) session.getAttribute("userId");
        if(userId==null){
            return "redirect:/";
        }                                   //AVA: SENDING USER IN MODEL TO THYMELEAF TO PAGE
        User user = service.findByUserId(userId);
        model.addAttribute("user", user);
        return "/a";
    }

    //AVA: ADMIN PAGES (endpoints): USES SESSION ATTRIBUTE TO CONTROL USER Role / ACCESS
   //NICKLAS
    @PostMapping("/users/{userId}/delete")
    public String deleteUser(@PathVariable int userId, HttpSession session, Model model) {
        // Indtil login findes, er der ingen bruger i sessionen, så vi bruger 0
        Integer sessionUserId = (Integer) session.getAttribute("currentUserId");
        int currentUserId = (sessionUserId != null) ? sessionUserId : 0;
            //ATTRIBUTTEN HEDDER UserId
        try {
            service.deleteUser(userId, currentUserId);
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
        Role role = (Role) session.getAttribute("userRole"); //AVA: PARSING/CASTING FROM OBJECT TO Role
        if (role != Role.ADMIN){
            return "redirect:/a";
        }//AVA: THIS IS WHERE AN EMPTY CONSTRUCTOR IS USEFUL
        model.addAttribute("user", new User());
        model.addAttribute("roles", Role.values());
        return "admin/createUser";
    }

    //AVA
    @PostMapping("admin/createUser")
    public String postCreateUser(HttpSession session,
                                 @ModelAttribute User user,
                                 Model model){
        Role role = (Role) session.getAttribute("userRole");
        if(role != Role.ADMIN){
            return "redirect:/a";
        }
        //AVA: CHECKING IF USERNAME EXISTS   , this is what prints 'User not found'
        if(service.findByUsername(user.getUsername()) !=null){
            model.addAttribute("error", "Username already exists");
            model.addAttribute("roles", Role.values());
            return "admin/createUser";
        }
        service.createUser(user);
        return "redirect:/users";
    }

}