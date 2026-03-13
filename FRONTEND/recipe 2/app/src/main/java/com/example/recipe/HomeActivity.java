    package com.example.recipe;

    import android.content.Intent;
    import android.os.Bundle;
    import android.text.Editable;
    import android.text.TextWatcher;
    import android.view.View;
    import android.widget.Button;
    import android.widget.EditText;
    import android.widget.ProgressBar;
    import android.widget.Toast;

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

    public class HomeActivity extends AppCompatActivity implements RecipeAdapter.OnItemClick {

        EditText etIngredients;
        Button btnCamera, btnAddRecipe, btnAdd, btnEdit, btnDelete;
        RecyclerView rv;
        ProgressBar pb;

        RecipeAdapter adapter;
        ApiService api;
        List<Recipe> items = new ArrayList<>();

        @Override
        protected void onCreate(Bundle s) {
            super.onCreate(s);
            setContentView(R.layout.activity_home);

            etIngredients = findViewById(R.id.etIngredients);
            btnCamera = findViewById(R.id.btnCamera);
            btnEdit = findViewById(R.id.btnEdit);
            rv = findViewById(R.id.rvHomeRecipes);
            pb = findViewById(R.id.progressBarHome);
            btnAdd = findViewById(R.id.btnadd);

            rv.setLayoutManager(new LinearLayoutManager(this));
            adapter = new RecipeAdapter(items, this);
            rv.setAdapter(adapter);

            api = ApiClient.getService();

            loadAllRecipes();

            etIngredients.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) { }
                @Override
                public void afterTextChanged(Editable s) {
                    String query = s.toString().trim();
                    if (query.isEmpty()) loadAllRecipes();
                    else searchRecipes(query);
                }
            });

            btnCamera.setOnClickListener(v -> startActivity(new Intent(this, CameraActivity.class)));

            btnAdd.setOnClickListener(v ->
                    startActivity(new Intent(this, AddRecipeActivity.class)));

            btnEdit.setOnClickListener(v ->
                    startActivity(new Intent(this, ManageRecipesActivity.class)));


            String rfJson = getIntent().getStringExtra("roboflow_json");
            if (rfJson != null) {
                String ingredients = extractLabelsFromRoboflow(rfJson);
                etIngredients.setText(ingredients);
                searchRecipes(ingredients);
            }
        }
        void loadAllRecipes() {
            pb.setVisibility(View.VISIBLE);
            api.getAllRecipes().enqueue(new Callback<List<Recipe>>() {
                @Override
                public void onResponse(Call<List<Recipe>> call, Response<List<Recipe>> res) {
                    pb.setVisibility(View.GONE);
                    if (res.isSuccessful() && res.body() != null) {
                        items = res.body();
                        adapter.setData(res.body());
                    } else {
                        Toast.makeText(HomeActivity.this, "Không có dữ liệu!", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<List<Recipe>> call, Throwable t) {
                    pb.setVisibility(View.GONE);
                    Toast.makeText(HomeActivity.this, "Lỗi: "+t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        void searchRecipes(String q) {
            pb.setVisibility(View.VISIBLE);
            api.searchRecipes(q).enqueue(new Callback<List<Recipe>>() {
                @Override
                public void onResponse(Call<List<Recipe>> call, Response<List<Recipe>> res) {
                    pb.setVisibility(View.GONE);
                    if (res.isSuccessful() && res.body() != null) {
                        adapter.setData(res.body());
                    }
                }
                @Override
                public void onFailure(Call<List<Recipe>> call, Throwable t) {
                    pb.setVisibility(View.GONE);
                    Toast.makeText(HomeActivity.this, "Lỗi: "+t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        private String extractLabelsFromRoboflow(String json) {
            try {
                JSONObject root = new JSONObject(json);
                if (!root.has("predictions")) return "";
                JSONArray arr = root.getJSONArray("predictions");
                List<String> labels = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o.has("class")) labels.add(o.getString("class"));
                }
                return String.join(",", labels);
            } catch (Exception e) { return ""; }
        }

        @Override
        public void onItemClick(Recipe r){
            Intent i = new Intent(this, RecipeDetailActivity.class);
            i.putExtra("recipe_id", r.getId());
            startActivity(i);
        }
    }
