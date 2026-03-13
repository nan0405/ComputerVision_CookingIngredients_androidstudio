package com.example.recipe;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recipe.adapter.ManageRecipeAdapter;
import com.example.recipe.api.ApiClient;
import com.example.recipe.api.ApiService;
import com.example.recipe.model.Recipe;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageRecipesActivity extends AppCompatActivity implements ManageRecipeAdapter.OnItemAction {

    RecyclerView rv;
    ProgressBar pb;
    ManageRecipeAdapter adapter;
    ApiService api;
    List<Recipe> recipes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_recipes);

        rv = findViewById(R.id.rvManageRecipes);
        pb = findViewById(R.id.progressBarManage);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageRecipeAdapter(recipes, this);
        rv.setAdapter(adapter);

        api = ApiClient.getService();

        loadRecipes();
    }

    private void loadRecipes() {
        pb.setVisibility(View.VISIBLE);
        api.getAllRecipes().enqueue(new Callback<List<Recipe>>() {
            @Override
            public void onResponse(Call<List<Recipe>> call, Response<List<Recipe>> response) {
                pb.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    recipes = response.body();
                    adapter.setData(recipes);
                }
            }

            @Override
            public void onFailure(Call<List<Recipe>> call, Throwable t) {
                pb.setVisibility(View.GONE);
                Toast.makeText(ManageRecipesActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDeleteClick(Recipe recipe) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa món ăn")
                .setMessage("Bạn có chắc muốn xóa " + recipe.getTitle() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> deleteRecipe(recipe))
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onEditClick(Recipe recipe) {
        Intent intent = new Intent(this, EditRecipeActivity.class);
        intent.putExtra("recipe_id", recipe.getId());
        startActivity(intent);
    }

    private void deleteRecipe(Recipe recipe) {
        pb.setVisibility(View.VISIBLE);
        api.deleteRecipe(recipe.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                pb.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(ManageRecipesActivity.this, "Xóa thành công", Toast.LENGTH_SHORT).show();
                    loadRecipes();
                } else {
                    Toast.makeText(ManageRecipesActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                pb.setVisibility(View.GONE);
                Toast.makeText(ManageRecipesActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
