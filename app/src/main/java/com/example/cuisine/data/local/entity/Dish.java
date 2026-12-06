package com.example.cuisine.data.local.entity;

import androidx.room.*;
import androidx.annotation.NonNull;

@Entity(tableName = "dishes")
public class Dish {
    @PrimaryKey public long id;
    public long cookId;
    public String cookName;
    public String cookArea;         // quartier du cuisinier (affichage)
    @NonNull public String name = "";
    public String description;
    public double price;
    public String category;
    public String photoUrl;
    public String photoLocalPath;   // photo prise avec la caméra
    public double latitude;
    public double longitude;
    public double distanceKm;
    public float rating;
    public long updatedAt;
}
