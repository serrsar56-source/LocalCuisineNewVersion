package com.example.cuisine.data.remote;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;
import com.example.cuisine.data.remote.dto.*;

public interface ApiService {
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<LoginResponse> register(@Body RegisterRequest request);

    @GET("dishes")
    Call<PageResponse<DishDto>> getDishes(@Query("page") int page, @Query("size") int size,
                                          @Query("category") String category);

    @GET("dishes/nearby")
    Call<PageResponse<DishDto>> getNearby(@Query("lat") double lat, @Query("lng") double lng,
                                          @Query("radius") int radiusKm);

    @GET("dishes/{id}")
    Call<DishDto> getDish(@Path("id") long id);

    @POST("dishes")
    Call<DishDto> createDish(@Body DishDto dish);

    @Multipart
    @POST("dishes/{id}/photo")
    Call<Void> uploadPhoto(@Path("id") long id, @Part MultipartBody.Part photo);

    @POST("orders")
    Call<OrderDto> createOrder(@Body OrderRequest request);
}
