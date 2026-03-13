package com.example.recipe;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recipe.adapter.RecipeAdapter;
import com.example.recipe.api.ApiClient;
import com.example.recipe.api.ApiService;
import com.example.recipe.model.Recipe;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeListActivity extends AppCompatActivity implements RecipeAdapter.OnItemClick {

    RecyclerView rv;
    RecipeAdapter adapter;
    ApiService api;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);

        rv = new RecyclerView(this);
        rv.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));
        setContentView(rv);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(new ArrayList<>(), this);
        rv.setAdapter(adapter);

        api = ApiClient.getService();

        Intent in = getIntent();
        String query = in.getStringExtra("query");
        String rfJson = in.getStringExtra("roboflow_json");

        if (rfJson != null) {
            query = extractLabelsFromRoboflow(rfJson);
            Log.d("RF_LABELS", "Ingredients from image: " + query);
        }

        if (query == null) query = "";

        fetchRecipes(query);
    }


    private String extractLabelsFromRoboflow(String json) {
        try {
            JSONObject root = new JSONObject(json);

            if (!root.has("predictions")) return "";

            JSONArray arr = root.getJSONArray("predictions");

            List<String> labels = new ArrayList<>();

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                if (obj.has("class")) {
                    String label = obj.getString("class");
                    labels.add(label);
                }
            }

            return String.join(",", labels);

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }


    void fetchRecipes(String q) {
        Call<List<Recipe>> call = api.searchRecipes(q);

        call.enqueue(new Callback<List<Recipe>>() {
            @Override
            public void onResponse(Call<List<Recipe>> call, Response<List<Recipe>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setData(response.body());
                } else {
                    Log.e("API", "Search failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Recipe>> call, Throwable t) {
                Log.e("API", "fail", t);
            }
        });
    }


    @Override
    public void onItemClick(Recipe r) {
        Intent i = new Intent(this, HomeActivity.class);
        i.putExtra("recipe_id", r.getId());
        startActivity(i);
    }
}