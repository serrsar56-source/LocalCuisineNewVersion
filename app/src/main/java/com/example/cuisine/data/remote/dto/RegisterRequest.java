package com.example.cuisine.data.remote.dto;

public class RegisterRequest {
    public String name;
    public String email;
    public String password;
    public String role;   // CLIENT ou COOK

    public RegisterRequest(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
