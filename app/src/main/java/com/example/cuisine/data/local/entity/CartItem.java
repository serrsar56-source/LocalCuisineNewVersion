package com.example.cuisine.data.local.entity;

import androidx.room.*;
import androidx.annotation.NonNull;

@Entity(tableName = "cart_items", indices = {@Index(value = "dishId", unique = true)})
public class CartItem {
    @PrimaryKey(autoGenerate = true) public long id;
    public long dishId;
    public String name;
    public double price;
    public String photoUrl;
    public int quantity;
    public long addedAt;
}
