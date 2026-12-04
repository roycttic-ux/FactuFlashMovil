package com.example.myapplication.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;
import com.google.gson.JsonObject;

public interface ApiService {

    // ── AUTH ──────────────────────────────────────────────────────────────────
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/logout")
    Call<JsonObject> logout(@Header("Authorization") String token);

    @GET("auth/me")
    Call<JsonObject> getMe(@Header("Authorization") String token);

    // ── DASHBOARD ─────────────────────────────────────────────────────────────
    @GET("dashboard/stats")
    Call<JsonObject> getDashboardStats(@Header("Authorization") String token);

    // ── PRODUCTS ──────────────────────────────────────────────────────────────
    @GET("products")
    Call<JsonObject> getProducts(@Header("Authorization") String token,
                                  @Query("page") int page);

    @GET("products/low-stock")
    Call<JsonObject> getLowStockProducts(@Header("Authorization") String token);

    @DELETE("products/{id}")
    Call<JsonObject> deleteProduct(@Header("Authorization") String token,
                                    @Path("id") int id);

    // ── INVOICES ──────────────────────────────────────────────────────────────
    @GET("invoices")
    Call<JsonObject> getInvoices(@Header("Authorization") String token,
                                  @Query("page") int page);

    @GET("invoices/{id}")
    Call<JsonObject> getInvoice(@Header("Authorization") String token,
                                 @Path("id") int id);

    @DELETE("invoices/{id}")
    Call<JsonObject> deleteInvoice(@Header("Authorization") String token,
                                    @Path("id") int id);

    // ── CUSTOMERS ─────────────────────────────────────────────────────────────
    @GET("customers")
    Call<JsonObject> getCustomers(@Header("Authorization") String token,
                                   @Query("page") int page);

    @DELETE("customers/{id}")
    Call<JsonObject> deleteCustomer(@Header("Authorization") String token,
                                     @Path("id") int id);
}
