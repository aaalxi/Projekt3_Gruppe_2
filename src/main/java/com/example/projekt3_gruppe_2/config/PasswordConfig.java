package com.example.projekt3_gruppe_2.config;

import com.example.projekt3_gruppe_2.model.Brand;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder getEncoder(){
        return new BCryptPasswordEncoder();
    }

    public static void main(String[]args){
        int i = 123;
        System.out.println(i);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.matches("1234", "$2a$10$/h8upgAMsvJs6knWd.WtXOKXF1gbgYdq3aVwJrzFGPcFbvvr81C9W"));
    }

}
