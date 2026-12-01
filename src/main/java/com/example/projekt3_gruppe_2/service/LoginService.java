package com.example.projekt3_gruppe_2.service;

import org.springframework.stereotype.Service;

@Service
public class LoginService {

    // Test admin login - Jesper
    private static final String DEMO_USERNAME = "admin";
    private static final String DEMO_PASSWORD = "password123";

    public boolean login(String userName, String password) {
        return DEMO_USERNAME.equals(userName) && DEMO_PASSWORD.equals(password);
    }
}
