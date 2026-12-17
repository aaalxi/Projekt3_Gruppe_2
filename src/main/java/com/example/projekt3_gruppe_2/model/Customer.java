package com.example.projekt3_gruppe_2.model;

//Jesper
public class Customer {
    private int customerId;
    private String name;
    private String email;
    private String phoneNumber;

    // Jesper - Tom konstruktør, som bruges af Spring ved formular.
    public Customer() {
    }

    public Customer(int customerId,
                    String name,
                    String email,
                    String phoneNumber) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
