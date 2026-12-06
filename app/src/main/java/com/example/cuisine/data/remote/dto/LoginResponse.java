package com.example.cuisine.data.remote.dto;

public class LoginResponse {
    public String token;
    public long userId;
    public String role;   // CLIENT ou COOK
    public String name;
}
