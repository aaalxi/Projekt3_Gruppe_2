package com.example.projekt3_gruppe_2.model;

//Mikkel
public class Customer {
    private int customerId;
    private String name;
    private String email;
    private String phoneNumber;

    public Customer(int customerId,
                    String name,
                    String email,
                    String phoneNumber) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
}
