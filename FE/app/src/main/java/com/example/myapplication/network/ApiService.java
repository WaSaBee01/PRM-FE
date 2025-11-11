package com.example.myapplication.network;

import com.example.myapplication.models.Product;

import java.util.Map;

import retrofit2.Call;
import java.util.List;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;


public interface ApiService {
    @POST("api/auth/register")
    Call<Map<String, Object>> register(@Body Map<String, String> body);

    @POST("api/auth/login")
    Call<Map<String, Object>> login(@Body Map<String, String> body);

    @GET("api/products")
    Call<List<Product>> getProducts();

    @GET("api/products/{id}")
    Call<Product> getProductById(@Path("id") String productId);

    @POST("api/orders")
    Call<Map<String, Object>> createOrder(@Header("Authorization") String bearerToken,
                                          @Body Map<String, Object> body);

    @GET("api/orders/allOrders")
    Call<Map<String, Object>> getMyOrders(@Header("Authorization") String bearerToken);

    @GET("api/orders/{id}")
    Call<Map<String, Object>> getOrderById(@Header("Authorization") String bearerToken,
                                           @Path("id") String id);

    @PUT("api/orders/{id}/cancel")
    Call<Map<String, Object>> cancelOrder(@Header("Authorization") String bearerToken,
                                          @Path("id") String id);

    @POST("api/products")
    Call<Map<String, Object>> adminCreateProduct(
            @Header("Authorization") String bearerToken,
            @Body Map<String, Object> body
    );

    @PUT("api/products/{id}")
    Call<Map<String, Object>> adminUpdateProduct(
            @Header("Authorization") String bearerToken,
            @Path("id") String id,
            @Body Map<String, Object> body
    );

    @DELETE("api/products/{id}")
    Call<Map<String, Object>> adminDeleteProduct(
            @Header("Authorization") String bearerToken,
            @Path("id") String id
    );


}

