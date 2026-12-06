package com.example.cuisine.data.local.entity;

import androidx.room.*;
import androidx.annotation.NonNull;

@Entity(tableName = "order_items",
        foreignKeys = @ForeignKey(entity = Order.class, parentColumns = "id",
                                  childColumns = "orderId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("orderId")})
public class OrderItem {
    @PrimaryKey(autoGenerate = true) public long id;
    public long orderId;
    public long dishId;
    public String name;
    public double unitPrice;
    public int quantity;
}
