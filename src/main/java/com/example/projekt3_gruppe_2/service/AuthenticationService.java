package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

//Nicklas, Ava
@Service
public class AuthenticationService {
    private final UserRepository repository;
    private  final PasswordEncoder encoder;
    private static final String ROLE_KEY = "userRole";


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

    //Ava
    public boolean allowedAccess (User user, String password){
        return encoder.matches(password, user.getPassword());
    }

    // Nicklas - Checker personen som er logged ins rolle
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

    public boolean canEditLeasing(HttpSession session) {return hasAnyRole(session, Role.ADMIN,  Role.DATA_REGISTRATION);}

    public boolean canCreateCars(HttpSession session) {
        return hasAnyRole(session, Role.DATA_REGISTRATION, Role.ADMIN);
    }

    public boolean canCreateCondition(HttpSession session) {
        return hasAnyRole(session, Role.DAMAGE_AND_REPAIR, Role.ADMIN);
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

    public boolean isDataRegistration (HttpSession session){
        return hasAnyRole(session, Role.DATA_REGISTRATION);
    }

    public boolean canSeeCars(HttpSession session) {
        return isLoggedIn(session);   // alle roller må se bilmenuen (liste/detaljer)
    }

    public boolean canSeeLeasing(HttpSession session) {
        return hasAnyRole(session, Role.DATA_REGISTRATION, Role.ADMIN, Role.BUSINESS_DEVELOPER);
    }

    public boolean canSeeCustomers(HttpSession session) {
        return hasAnyRole(session, Role.DATA_REGISTRATION, Role.ADMIN);
    }

    public boolean canSeeConditions(HttpSession session) {
        return hasAnyRole(session, Role.DAMAGE_AND_REPAIR, Role.ADMIN, Role.BUSINESS_DEVELOPER);
    }

    public boolean canSeeUsers(HttpSession session) {
        return isAdmin(session);
    }

    public boolean canSeeLocations(HttpSession session) {
        return isAdmin(session);
    }

    public boolean canSeeTrimLevels(HttpSession session) {
        return hasAnyRole(session, Role.DATA_REGISTRATION, Role.ADMIN);
    }

    // Nicklas - Checks if the user has permission to se the navbar link
    public void buildNav(HttpSession session, Model model) {
        model.addAttribute("navLoggedIn", isLoggedIn(session));
        model.addAttribute("navCars", canSeeCars(session));
        model.addAttribute("navLeasing", canSeeLeasing(session));
        model.addAttribute("navCustomers", canSeeCustomers(session));
        model.addAttribute("navConditions", canSeeConditions(session));
        model.addAttribute("navUsers", canSeeUsers(session));
        model.addAttribute("navLocations", canSeeLocations(session));
        model.addAttribute("navTrimLevels", canSeeTrimLevels(session));
        model.addAttribute("navEditLeasing", canEditLeasing(session));
        model.addAttribute("navCreateCondition", canCreateCondition(session));
    }

    public boolean canSeeLeasedCars(HttpSession session) {
        return hasAnyRole(session,
                Role.ADMIN,
                Role.BUSINESS_DEVELOPER,
                Role.DATA_REGISTRATION,
                Role.DAMAGE_AND_REPAIR);
    }

    public boolean canSeeMonthlyIncome(HttpSession session) {
        return hasAnyRole(session,
                Role.BUSINESS_DEVELOPER);
    }

    public boolean canSeeMaintenance(HttpSession session) {
        return hasAnyRole(session,
                Role.ADMIN,
                Role.DAMAGE_AND_REPAIR,
                Role.DATA_REGISTRATION);
    }

    public boolean canSeeSellable(HttpSession session) {
        return hasAnyRole(session,
                Role.ADMIN,
                Role.BUSINESS_DEVELOPER,
                Role.DATA_REGISTRATION);
    }

    public boolean canSeeSold(HttpSession session) {
        return hasAnyRole(session,
                Role.ADMIN,
                Role.BUSINESS_DEVELOPER,
                Role.DATA_REGISTRATION);
    }

    public void buildDashboard(HttpSession session, Model model) {
        model.addAttribute("dashboardLeased", canSeeLeasedCars(session));
        model.addAttribute("dashboardIncome", canSeeMonthlyIncome(session));
        model.addAttribute("dashboardMaintenance", canSeeMaintenance(session));
        model.addAttribute("dashboardSellable", canSeeSellable(session));
        model.addAttribute("dashboardSold", canSeeSold(session));
    }
}
