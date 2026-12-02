package com.example.projekt3_gruppe_2.model;

public class User {
    private int userId;
    private String userName;
    private String passwordHashed;
    private Role role;

    //AVA HAR LAVET HER INDTIL VIDERE, SKRIV JERES NAVN UDFRA DET I LAVER HER,
    public User (int userId, String userName, String password, Role role){
        this.userId=userId;
        this.userName=userName;
        this.passwordHashed =password;
        this.role=role;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPasswordHashed() {
        return passwordHashed;
    }

    public void setPasswordHashed(String passwordHashed) {
        this.passwordHashed = passwordHashed;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}