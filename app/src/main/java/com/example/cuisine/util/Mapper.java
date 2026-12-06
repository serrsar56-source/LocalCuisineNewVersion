package com.example.cuisine.util;

import java.util.ArrayList;
import java.util.List;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.data.remote.dto.DishDto;

public final class Mapper {
    private Mapper() {}

    public static Dish toEntity(DishDto d) {
        Dish e = new Dish();
        e.id = d.id;
        e.cookId = d.cookId;
        e.cookName = d.cookName;
        e.name = d.name == null ? "" : d.name;
        e.description = d.description;
        e.price = d.price;
        e.category = d.category;
        e.photoUrl = d.photoUrl;
        e.latitude = d.latitude;
        e.longitude = d.longitude;
        e.distanceKm = d.distanceKm;
        e.rating = d.rating;
        e.updatedAt = System.currentTimeMillis();
        return e;
    }

    public static List<Dish> toEntities(List<DishDto> list) {
        List<Dish> out = new ArrayList<>();
        if (list != null) for (DishDto d : list) out.add(toEntity(d));
        return out;
    }
}
