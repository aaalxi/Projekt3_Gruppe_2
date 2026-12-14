package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    private final AuthenticationService service;


    public LoginController(AuthenticationService service) {
        this.service = service;
    }

    // Jesper - Viser login-siden, når brugeren åbner hjemmesiden på "/".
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
        String trimmedUsername = username.trim();
        User user = service.login(trimmedUsername, password);
        if (user==null){
            model.addAttribute("error", "Wrong password or username");
            return "index";     //Ava, not using redirect here to not lose error
        } //logic for handling for role and pages is missing
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("userRole", user.getRole()); //AVA: ENUM SAVED IN SESSION
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/";
    }


}
