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


    public LoginController(LoginService service) {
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
                        @RequestParam String userName,
                        @RequestParam String password){
        User user = service.login(userName, password);
        if (user==null){
            model.addAttribute("error", "Wrong password or username");
            return "/";
        } //logic for handling for role and pages is missing
        session.setAttribute("userId", user.getUserId());   //INT
        session.setAttribute("thisUserRole", user.getRole()); //AVA: ENUM SAVED IN SESSION
        return "redirect:/a";
    }
    //AVA: .invalidate() METHOD DESTROYS THE SESSION
    @PostMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/";
    }


}
