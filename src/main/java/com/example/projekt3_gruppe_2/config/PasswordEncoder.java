package com.example.projekt3_gruppe_2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Bean
public class PasswordEncoder {


    public PasswordEncoder PasswordEncoder(){
        return new BCryptPasswordEncoder();
    }

}