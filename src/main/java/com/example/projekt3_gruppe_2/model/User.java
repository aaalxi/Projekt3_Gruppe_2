package com.example.projekt3_gruppe_2.model;

public class User {
    private int userId;
    private String userName;
    private String password;
    private Role role;

    //AVA HAR LAVET HER INDTIL VIDERE, SKRIV JERES NAVN UDFRA DET I LAVER HER,
    public User(int userId, String userName, String password, Role role) {
        this.userId = userId;
        this.userName = userName;
        this.password = password;
        this.role = role;
    }

    //ENUM FOR USERS IN SYSTEM
    public enum Role {
        ADMIN,
        DATA_REGISTRATION,
        DAMAGE_AND_REPAIR,
        BUSINESS_DEVELOPER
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }
}
