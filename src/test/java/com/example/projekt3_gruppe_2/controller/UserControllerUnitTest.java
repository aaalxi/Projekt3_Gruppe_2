package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.User;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerUnitTest {

    @Mock
    private UserService service;
    @Mock
    private AuthenticationService auth;
    @Mock
    private HttpSession session;
    @Mock
    private User user;

    private Model model;
    private UserController controller;
/*
    @BeforeEach
    void setUp() {
        model = new ExtendedModelMap();
        controller = new UserController(service, auth);
    }
*/
    // ---------- Access Check  ----------

    @Test
    void showUsers_redirectsToFrontpage_whenNotAdmin() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(false);

        // Execution
        String view = controller.showUsers(model, session);

        // Postcondition
        assertEquals("redirect:/a", view);
        verifyNoInteractions(service);
    }

    @Test
    void editUser_redirectsToFrontpage_whenNotAdmin() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(false);

        // Execution
        String view = controller.editUser(1, model, session, false);

        // Postcondition
        assertEquals("redirect:/a", view);
        verifyNoInteractions(service);
    }

    @Test
    void createUserForm_redirectsToFrontpage_whenNotAdmin() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(false);

        // Execution
        String view = controller.createUser(session, model);

        // Postcondition
        assertEquals("redirect:/a", view);
    }

    @Test
    void frontpage_redirectsToRoot_whenNotLoggedIn() {
        // Precondition
        when(auth.isLoggedIn(session)).thenReturn(false);

        // Execution
        String view = controller.frontpage(session, model);

        // Postcondition
        assertEquals("redirect:/", view);
        verifyNoInteractions(service);
    }

    // ---------- Delete User  ----------

    @Test
    void deleteUser_redirectsToFrontpage_whenNotAdmin() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(false);

        // Execution
        String view = controller.deleteUser(2, session, model);

        // Postcondition
        assertEquals("redirect:/a", view);
        verifyNoInteractions(service);
    }

    @Test
    void deleteUser_passesTargetAndSessionUserIdToService_andRedirects() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(true);
        when(session.getAttribute("currentUserId")).thenReturn(1);

        // Execution
        String view = controller.deleteUser(2, session, model);

        // Postcondition
        assertEquals("redirect:/users", view);
        verify(service).deleteUser(2, 1);
    }

    @Test
    void deleteUser_showsErrorOnEditView_whenServiceThrows() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(true);
        when(session.getAttribute("currentUserId")).thenReturn(1);
        doThrow(new IllegalArgumentException("You cannot delete yourself")).when(service).deleteUser(1, 1);
        when(service.getByUserId(1)).thenReturn(user);

        // Execution
        String view = controller.deleteUser(1, session, model);

        // Postcondition
        assertEquals("userEdit", view);
        assertEquals("You cannot delete yourself", model.getAttribute("error"));
    }

        // ---------- postCreateUser ----------

    @Test
    void postCreateUser_redirectsToFrontpage_whenNotAdmin() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(false);

        // Execution
        String view = controller.postCreateUser(session, user, model);

        // Postcondition
        assertEquals("redirect:/a", view);
        verify(service, never()).createUser(any());
    }

    @Test
    void postCreateUser_showsError_whenUsernameAlreadyExists() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(true);
        when(user.getUsername()).thenReturn("jesper");
        when(service.getByUsername("jesper")).thenReturn(mock(User.class));

        // Execution
        String view = controller.postCreateUser(session, user, model);

        // Postcondition
        assertEquals("admin/createUser", view);
        assertEquals("Username already exists", model.getAttribute("error"));
        assertNotNull(model.getAttribute("roles"));
        verify(service, never()).createUser(any());
    }


    @Test
    void postCreateUser_createsUserAndRedirects_whenUsernameIsFree() {
        // Precondition
        when(auth.isAdmin(session)).thenReturn(true);
        when(user.getUsername()).thenReturn("newuser");
        when(service.getByUsername("newuser")).thenReturn(null);

        // Execution
        String view = controller.postCreateUser(session, user, model);

        // Postcondition
        assertEquals("redirect:/users", view);
        verify(service).createUser(user);
    }


}