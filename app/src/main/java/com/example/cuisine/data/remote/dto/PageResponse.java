package com.example.cuisine.data.remote.dto;

import java.util.List;

public class PageResponse<T> {
    public int page;
    public int total;
    public List<T> items;
}
