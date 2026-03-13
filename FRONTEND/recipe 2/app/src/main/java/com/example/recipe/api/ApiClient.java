// ApiClient.java
package com.example.recipe.api;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    static final String BASE_API = "http://192.168.1.107:5189/api/";
    static Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_API)
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    public static ApiService getService()
    {
        return retrofit.create(ApiService.class);
    }
}
