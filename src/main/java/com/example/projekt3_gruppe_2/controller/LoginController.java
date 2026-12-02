package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.service.LoginService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final LoginService service;

    // LoginService kontrollerer brugerens loginoplysninger. - Jesper
    public LoginController(LoginService service) {
        this.service = service;
    }

    // Viser login-siden, når brugeren åbner hjemmesiden på "/". - Jesper
    @GetMapping("/")
    public String showLoginPage() {
        return "index";
    }

//Ava
    @PostMapping("/login")
    public String login(HttpSession session,
                        Model model,
                        @RequestParam String username,
                        @RequestParam String password){
        User user = service.login(username, password);
        if (user==null){
            model.addAttribute("error", "Wrong password or username");
            return "redirect:/login";
        } //logic for handling for role and pages is missing
        session.setAttribute("userId", user.getUserId());
        return "redirect:/";
    }







    /*
    // Kontrollerer loginoplysningerne og viser en fejl, hvis login afvises. - Jesper
    @PostMapping("/login")
    public String login(@RequestParam String userName,
                        @RequestParam String password,
                        Model model) {
        if (service.login(userName, password)) {
            return "redirect:/";
        }

        // Besked som vises hvis login afvises. - Jesper
        model.addAttribute("error", "Username or Password is incorrect.");
        return "index";
    }*/
}
