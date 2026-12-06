package com.example.cuisine.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "users", indices = {@Index(value = "email", unique = true)})
public class User {
    @PrimaryKey(autoGenerate = true) public long id;
    public String name;
    @NonNull public String email = "";
    public String passwordHash;
    public String salt;
    public String role;        // CLIENT ou COOK
    public long createdAt;
}
