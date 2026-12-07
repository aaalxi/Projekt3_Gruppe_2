package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

//Ava
@Service
public class AuthenticationService {
    private final UserRepository repository;
    private  final PasswordEncoder encoder;

    private static final String ROLE_KEY = "userRole";


    //Ava: autowired i,
    public AuthenticationService(UserRepository repository, PasswordEncoder encoder){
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

    public Role getRole(HttpSession session) {
        return (Role) session.getAttribute(ROLE_KEY);
    }

    // Nicklas - Role... er en varargs (variable arguments), lader metoden accepter 0 eller flere
    // argumenter af den specifikke type.
    public boolean hasAnyRole(HttpSession session, Role... allowed) {
        Role role = getRole(session);
        for (Role r : allowed) {
            if (r == role) {
                return true;
            }
        }
        return false;
    }


    // Nicklas - Rolle checks,
    public boolean isLoggedIn(HttpSession session) {
        return getRole(session) != null;
    }

    public boolean canEditCars(HttpSession session) {
        return hasAnyRole(session, Role.DATA_REGISTRATION, Role.ADMIN);
    }

    public boolean canCreateCars(HttpSession session) {
        return hasAnyRole(session, Role.DATA_REGISTRATION, Role.ADMIN);
    }

    public boolean isBusinessDeveloper(HttpSession session) {
        return hasAnyRole(session, Role.BUSINESS_DEVELOPER);
    }

    public boolean isAdmin(HttpSession session) {
        return hasAnyRole(session, Role.ADMIN);
    }

    public boolean isDamageAndRepair(HttpSession session) {
        return hasAnyRole(session, Role.DAMAGE_AND_REPAIR);
    }



}
