package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.service.UserService;
import org.springframework.stereotype.Controller;

@Controller
public class UserController {

    private final UserService service;

    public UserController (UserService service){
        this.service=service;
    }







}