package com.example.cuisine.data.local.entity;

import androidx.room.*;
import androidx.annotation.NonNull;

@Entity(tableName = "orders")
public class Order {
    public static final String SYNC_PENDING = "PENDING";
    public static final String SYNC_SYNCED = "SYNCED";

    @PrimaryKey(autoGenerate = true) public long id;
    public String clientUuid;      // évite les doublons lors du renvoi
    public Long remoteId;          // id serveur (null tant que non envoyée)
    public double total;
    public String status;          // PENDING, ACCEPTED, PREPARING, READY, DONE, CANCELLED
    public String mode;            // PICKUP ou DELIVERY
    public String address;
    public String syncStatus;      // PENDING ou SYNCED
    public long createdAt;
}
