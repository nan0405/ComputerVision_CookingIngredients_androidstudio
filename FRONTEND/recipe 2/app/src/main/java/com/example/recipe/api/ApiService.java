package com.example.recipe.api;

import com.example.recipe.model.Recipe;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

import okhttp3.MultipartBody;
import retrofit2.http.Multipart;
import retrofit2.http.Part;


public interface ApiService {
    @GET("Recipes/search")
    Call<List<Recipe>> searchRecipes(@Query("ingredients") String ingredients);

    @GET("Recipes/{id}")
    Call<Recipe> getRecipe(@Path("id") int id);

    @POST("Recipes")
    Call<Recipe> addRecipe(@Body Recipe recipe);

    @GET("Recipes")
    Call<List<Recipe>> getAllRecipes();

    @PUT("recipes/{id}")
    Call<Recipe> updateRecipe(@Path("id") int id, @Body Recipe r);

    @DELETE("recipes/{id}")
    Call<Void> deleteRecipe(@Path("id") int id);

    @Multipart
    @POST("recipes/upload")
    Call<UploadResponse> uploadImage(@Part MultipartBody.Part file);


}