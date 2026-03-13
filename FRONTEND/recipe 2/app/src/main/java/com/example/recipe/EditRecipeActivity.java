package com.example.recipe;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.recipe.api.ApiClient;
import com.example.recipe.api.ApiService;
import com.example.recipe.model.Recipe;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditRecipeActivity extends AppCompatActivity {

    EditText etTitle, etNotes, etIngredients, etServings, etCategory, etCookMinutes, etImageUrl, etDifficulty, etSteps;
    Button btnSave;
    ProgressBar pb;

    ApiService api;
    int recipeId;
    Recipe recipe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        etTitle = findViewById(R.id.etTitle);
        etNotes = findViewById(R.id.etNotes);
        etIngredients = findViewById(R.id.etIngredients);
        etServings = findViewById(R.id.etServings);
        etCategory = findViewById(R.id.etCategory);
        etCookMinutes = findViewById(R.id.etCookMinutes);
        etImageUrl = findViewById(R.id.etImageUrl);
        etDifficulty = findViewById(R.id.etDifficulty);
        etSteps = findViewById(R.id.etSteps);
        btnSave = findViewById(R.id.btnSave);
        pb = findViewById(R.id.pbAdd);

        btnSave.setText("CẬP NHẬT MÓN ĂN");

        api = ApiClient.getService();
        recipeId = getIntent().getIntExtra("recipe_id", 0);

        loadRecipeData();

        btnSave.setOnClickListener(v -> updateRecipe());
    }

    private void loadRecipeData() {
        pb.setVisibility(android.view.View.VISIBLE);
        api.getRecipe(recipeId).enqueue(new Callback<Recipe>() {
            @Override
            public void onResponse(Call<Recipe> call, Response<Recipe> response) {
                pb.setVisibility(android.view.View.GONE);
                if(response.isSuccessful() && response.body() != null){
                    recipe = response.body();
                    etTitle.setText(recipe.getTitle());
                    etNotes.setText(recipe.getNotes());
                    etIngredients.setText(recipe.getIngredientsText());
                    etServings.setText(String.valueOf(recipe.getServings()));
                    etCategory.setText(recipe.getCategory());
                    etCookMinutes.setText(String.valueOf(recipe.getCookMinutes()));
                    etImageUrl.setText(recipe.getImageUrl());
                    etDifficulty.setText(recipe.getDifficulty());
                    List<String> steps = new Gson().fromJson(recipe.getSteps(), new TypeToken<List<String>>(){}.getType());
                    etSteps.setText(String.join("\n", steps));
                }
            }

            @Override
            public void onFailure(Call<Recipe> call, Throwable t) {
                pb.setVisibility(android.view.View.GONE);
                Toast.makeText(EditRecipeActivity.this, "Lỗi: "+t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateRecipe(){
        String title = etTitle.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        String ingredientsText = etIngredients.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();
        String difficulty = etDifficulty.getText().toString().trim();
        String stepsText = etSteps.getText().toString().trim();

        if(title.isEmpty() || ingredientsText.isEmpty() || stepsText.isEmpty()){
            Toast.makeText(this, "Nhập đầy đủ Tên món, Nguyên liệu và Các bước", Toast.LENGTH_LONG).show();
            return;
        }

        int servings = Integer.parseInt(etServings.getText().toString().trim());
        int cookMinutes = Integer.parseInt(etCookMinutes.getText().toString().trim());

        recipe.setTitle(title);
        recipe.setNotes(notes);
        recipe.setServings(servings);
        recipe.setCategory(category);
        recipe.setCookMinutes(cookMinutes);
        recipe.setImageUrl(imageUrl);
        recipe.setDifficulty(difficulty);
        recipe.setIngredientsFromText(ingredientsText);
        recipe.setStepsFromText(stepsText);

        pb.setVisibility(android.view.View.VISIBLE);
        api.updateRecipe(recipeId, recipe).enqueue(new Callback<Recipe>() {
            @Override
            public void onResponse(Call<Recipe> call, Response<Recipe> response) {
                pb.setVisibility(android.view.View.GONE);
                if(response.isSuccessful()){
                    Toast.makeText(EditRecipeActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditRecipeActivity.this, "Cập nhật thất bại", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Recipe> call, Throwable t) {
                pb.setVisibility(android.view.View.GONE);
                Toast.makeText(EditRecipeActivity.this, "Lỗi: "+t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
