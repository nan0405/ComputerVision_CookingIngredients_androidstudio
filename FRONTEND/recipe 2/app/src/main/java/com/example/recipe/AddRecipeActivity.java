package com.example.recipe;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.recipe.api.ApiClient;
import com.example.recipe.api.ApiService;
import com.example.recipe.model.Recipe;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddRecipeActivity extends AppCompatActivity {

    private EditText etTitle, etNotes, etIngredients, etServings, etCategory,
            etCookMinutes, etImageUrl, etDifficulty, etSteps;
    private Button btnSave;
    private ProgressBar pb;

    private ApiService api;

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

        api = ApiClient.getService();

        btnSave.setOnClickListener(v -> addRecipe());
    }

    private void addRecipe() {
        String title = etTitle.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        String ingredientsText = etIngredients.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim(); // URL trực tiếp
        String difficulty = etDifficulty.getText().toString().trim();
        String stepsText = etSteps.getText().toString().trim();

        if (title.isEmpty() || ingredientsText.isEmpty() || stepsText.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ Tên món, Nguyên liệu và Các bước.", Toast.LENGTH_LONG).show();
            return;
        }

        int servings = 0, cookMinutes = 0;
        try {
            servings = Integer.parseInt(etServings.getText().toString().trim());
            cookMinutes = Integer.parseInt(etCookMinutes.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số phần ăn và Thời gian nấu phải là số hợp lệ.", Toast.LENGTH_LONG).show();
            return;
        }

        Recipe newRecipe = new Recipe();
        newRecipe.setTitle(title);
        newRecipe.setNotes(notes);
        newRecipe.setServings(servings);
        newRecipe.setCategory(category);
        newRecipe.setCookMinutes(cookMinutes);
        newRecipe.setImageUrl(imageUrl); // lưu trực tiếp URL
        newRecipe.setDifficulty(difficulty);
        newRecipe.setCuisine("Việt Nam");
        newRecipe.setPrepMinutes(10);
        newRecipe.setSlug(generateSlug(title));
        newRecipe.setIngredientsFromText(ingredientsText);
        newRecipe.setStepsFromText(stepsText);

        pb.setVisibility(ProgressBar.VISIBLE);
        api.addRecipe(newRecipe).enqueue(new Callback<Recipe>() {
            @Override
            public void onResponse(Call<Recipe> call, Response<Recipe> response) {
                pb.setVisibility(ProgressBar.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AddRecipeActivity.this, "Thêm món ăn thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    try {
                        String err = response.errorBody().string();
                        Toast.makeText(AddRecipeActivity.this, "Thêm thất bại: " + err, Toast.LENGTH_LONG).show();
                        Log.e("API_ERROR", err);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<Recipe> call, Throwable t) {
                pb.setVisibility(ProgressBar.GONE);
                Toast.makeText(AddRecipeActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String generateSlug(String title) {
        if (title == null) return "";
        return title.toLowerCase().trim()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-");
    }
}
