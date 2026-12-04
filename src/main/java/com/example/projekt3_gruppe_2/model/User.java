package com.example.projekt3_gruppe_2.model;

public class User {
    private int userId;
    private String username;
    private String password;
    private Role role;

    //AVA HAR LAVET HER INDTIL VIDERE, SKRIV JERES NAVN UDFRA DET I LAVER HER,
    public User (int userId, String username, String password, Role role){
        this.userId=userId;
        this.username = username;
        this.password=password;
        this.role=role;
    }
    //AVA: USED TO SEND AN EMPTY USER OBJECT TO ADD TO MODEL AND SEND TO THYMELEAF
    public User(){
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}