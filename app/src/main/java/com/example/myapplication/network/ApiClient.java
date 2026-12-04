package com.example.myapplication.network;
import com.example.myapplication.BuildConfig;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
public final class ApiClient {
    private static Retrofit retrofit;
    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient http = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS)
                .callTimeout(45, TimeUnit.SECONDS)
                .addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                    .header("Accept", "application/json").build())).build();
            retrofit = new Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL)
                .client(http).addConverterFactory(GsonConverterFactory.create()).build();
        }
        return retrofit;
    }
}