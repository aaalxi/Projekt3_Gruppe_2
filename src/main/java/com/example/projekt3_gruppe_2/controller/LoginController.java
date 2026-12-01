package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.service.LoginService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final LoginService loginService;

    // LoginService kontrollerer brugerens loginoplysninger. - Jesper
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    // Viser login-siden, når brugeren åbner hjemmesiden på "/". - Jesper
    @GetMapping("/")
    public String showLoginPage() {
        return "index";
    }

    // Kontrollerer loginoplysningerne og viser en fejl, hvis login afvises. - Jesper
    @PostMapping("/login")
    public String login(@RequestParam String userName,
                        @RequestParam String password,
                        Model model) {
        if (loginService.login(userName, password)) {
            return "redirect:/";
        }

        // Besked som vises hvis login afvises. - Jesper
        model.addAttribute("error", "Username or Password is incorrect.");
        return "index";
    }
}
