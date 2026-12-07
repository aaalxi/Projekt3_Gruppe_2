package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

//Ava
@Service
public class LoginService {
    private final UserRepository repository;
    private  final PasswordEncoder encoder;


    //Ava: autowired i,
    public LoginService(UserRepository repository, PasswordEncoder encoder){
        this.repository=repository;
        this.encoder = encoder;
    }

    //Ava
    public User login(String username, String passwordHashed){
        User user = repository.findByUsername(username);
        if (user==null){
            return null;
        }
        if (allowedAccess(user, passwordHashed)){
            return user;
        } return null;
    }

    public boolean allowedAccess (User user, String password){
        return encoder.matches(password, user.getPassword());
    }


}
