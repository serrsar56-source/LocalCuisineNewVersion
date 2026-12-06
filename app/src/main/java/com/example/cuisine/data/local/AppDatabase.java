package com.example.cuisine.data.local;

import android.content.Context;
import androidx.room.*;
import com.example.cuisine.data.local.dao.*;
import com.example.cuisine.data.local.entity.*;

@Database(entities = {Dish.class, CartItem.class, Favorite.class, Order.class, OrderItem.class, User.class, Cook.class},
          version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract DishDao dishDao();
    public abstract CartDao cartDao();
    public abstract FavoriteDao favoriteDao();
    public abstract OrderDao orderDao();
    public abstract UserDao userDao();
    public abstract CookDao cookDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "cuisine.db")
                            .fallbackToDestructiveMigration()   // projet en développement : pas de migration
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
