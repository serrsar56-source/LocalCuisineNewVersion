package com.example.cuisine.data.local.entity;

import androidx.room.*;
import androidx.annotation.NonNull;

@Entity(tableName = "favorites")
public class Favorite {
    @PrimaryKey public long dishId;
    public long addedAt;
}
