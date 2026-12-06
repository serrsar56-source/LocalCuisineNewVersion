package com.example.cuisine.data.local.entity;

import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.List;

public class OrderWithItems {
    @Embedded public Order order;
    @Relation(parentColumn = "id", entityColumn = "orderId")
    public List<OrderItem> items;
}
