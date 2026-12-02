package com.example.projekt3_gruppe_2.service;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

//Ava
@Service
public class UserService {
    private final UserRepository repository;
    private  final PasswordEncoder encoder;


    //Ava: autowired i,
    public UserService (UserRepository repository, PasswordEncoder encoder){
        this.repository=repository;
        this.encoder = encoder;
    }

   //Ava: THIS METHOD ENCODES THE PASSWORD BEFORE SENDING TO REPO AND SAVING IN DB.
   public void addUser(User user){
        String hashedPassword = encoder.encode(user.getPasswordHashed());
        user.setPasswordHashed(hashedPassword);
        repository.addUser(user);
   }



}