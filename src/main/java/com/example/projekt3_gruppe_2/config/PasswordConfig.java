package com.example.projekt3_gruppe_2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;


@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder getEncoder(){
        return new BCryptPasswordEncoder();
    }

    public static void main(String[]args){
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "demo";
        String hashed_password = encoder.encode(password);
        System.out.println(hashed_password);
        System.out.println(encoder.matches(password, hashed_password));
    }
}




