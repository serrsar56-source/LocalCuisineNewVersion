package com.example.cuisine.data.remote.dto;

import java.util.ArrayList;
import java.util.List;

public class OrderRequest {
    public String clientUuid;
    public double total;
    public String mode;
    public String address;
    public List<Line> items = new ArrayList<>();

    public static class Line {
        public long dishId;
        public int quantity;
        public double unitPrice;
    }
}
