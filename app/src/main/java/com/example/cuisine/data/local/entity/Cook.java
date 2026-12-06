package com.example.cuisine.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Cuisinier : profil et localisation (table "cooks"). Ses plats référencent cookId. */
@Entity(tableName = "cooks")
public class Cook {
    @PrimaryKey public long id;
    @NonNull public String name = "";
    public String bio;
    public String specialty;
    public String area;            // quartier
    public String city;
    public double latitude;
    public double longitude;
    public float rating;
    public int yearsExperience;
    public boolean delivery;       // propose la livraison
    public long updatedAt;
}
