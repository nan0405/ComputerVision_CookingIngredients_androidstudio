package com.example.recipe;

import org.json.JSONArray;
import org.json.JSONException;
import android.graphics.Color; // Cần import Color
import android.os.Bundle;
import android.view.View; // Cần import View
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.recipe.api.ApiClient;
import com.example.recipe.api.ApiService;
import com.example.recipe.model.Recipe;

// MPAndroidChart imports
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
// import com.github.mikephil.charting.utils.ColorTemplate; // Không cần thiết

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeDetailActivity extends AppCompatActivity {
    ImageView img;
    TextView tvTitle, tvIngredients, tvSteps;

    TextView tvTotalCalories; // TextView mới
    PieChart nutritionPieChart; // PieChart mới

    ApiService api;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_recipe_detail);
        img = findViewById(R.id.detailImage);
        tvTitle = findViewById(R.id.detailTitle);
        tvIngredients = findViewById(R.id.detailIngredients);
        tvSteps = findViewById(R.id.detailSteps);

        // Ánh xạ các View mới
        tvTotalCalories = findViewById(R.id.tvTotalCalories);
        nutritionPieChart = findViewById(R.id.nutritionPieChart);

        api = ApiClient.getService();

        int id = getIntent().getIntExtra("recipe_id", -1);
        if (id != -1) fetchDetail(id);
    }

    void fetchDetail(int id) {
        Call<Recipe> call = api.getRecipe(id);
        call.enqueue(new Callback<Recipe>() {
            @Override
            public void onResponse(Call<Recipe> call, Response<Recipe> response) {
                Recipe r = response.body();
                if (r == null) return;

                tvTitle.setText(r.getTitle());
                tvIngredients.setText(r.getIngredientsText());

                String stepsJson = r.getSteps();
                if (stepsJson != null && !stepsJson.isEmpty()) {
                    try {
                        JSONArray arr = new JSONArray(stepsJson);
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < arr.length(); i++) {
                            sb.append("Bước ").append(i + 1)
                                    .append(": ").append(arr.getString(i).trim())
                                    .append("\n\n");
                        }
                        tvSteps.setText(sb.toString().trim());
                    } catch (JSONException e) {
                        e.printStackTrace();
                        tvSteps.setText(stepsJson);
                    }
                }

                if (r.getImageUrl() != null && !r.getImageUrl().isEmpty())
                    Glide.with(RecipeDetailActivity.this).load(r.getImageUrl()).into(img);

                // GỌI HÀM VẼ BIỂU ĐỒ
                displayNutritionInfo(r);
            }

            @Override
            public void onFailure(Call<Recipe> call, Throwable t) {
                // Xử lý lỗi
            }
        });
    }

    private void displayNutritionInfo(Recipe r) {
        if (r.getCalories() != null && r.getCalories() > 0) {
            tvTotalCalories.setText("🔥 Tổng Calo: " + r.getCalories() + " Kcal (trên " + r.getServings() + " khẩu phần)");
            tvTotalCalories.setVisibility(View.VISIBLE);
        } else {
            tvTotalCalories.setVisibility(View.GONE);
        }

        List<PieEntry> entries = new ArrayList<>();

        double fat = r.getFatGrams() != null ? r.getFatGrams() : 0.0;
        double protein = r.getProteinGrams() != null ? r.getProteinGrams() : 0.0;
        double fiber = r.getFiberGrams() != null ? r.getFiberGrams() : 0.0;

        double fatCal = fat * 9;
        double proteinCal = protein * 4;
        double carbCal = (r.getCalories() != null ? r.getCalories() : 0) - fatCal - proteinCal;
        if (carbCal < 0) carbCal = 0; // Tránh giá trị âm

        double totalCalMacros = fatCal + proteinCal + carbCal;

        if (totalCalMacros > 0) {
            if (fatCal > 0) entries.add(new PieEntry((float) fatCal, "Béo"));
            if (proteinCal > 0) entries.add(new PieEntry((float) proteinCal, "Đạm"));
            if (carbCal > 0) entries.add(new PieEntry((float) carbCal, "Carb"));

            PieDataSet dataSet = new PieDataSet(entries, "");
            int[] colors = new int[]{
                    Color.rgb(255, 193, 7),
                    Color.rgb(76, 175, 80),
                    Color.rgb(255, 87, 34),
            };
            dataSet.setColors(colors);
            dataSet.setValueTextColor(Color.WHITE);
            dataSet.setValueTextSize(12f);
            dataSet.setSliceSpace(2f);

            PieData data = new PieData(dataSet);
            data.setValueFormatter(new PercentFormatter(nutritionPieChart));
            nutritionPieChart.setData(data);
            nutritionPieChart.setUsePercentValues(true);
            nutritionPieChart.getDescription().setEnabled(false);
            nutritionPieChart.setDrawHoleEnabled(true);
            nutritionPieChart.setHoleColor(Color.WHITE);
            nutritionPieChart.setTransparentCircleRadius(58f);
            nutritionPieChart.setHoleRadius(50f);
            nutritionPieChart.setEntryLabelColor(Color.BLACK);
            nutritionPieChart.setEntryLabelTextSize(10f);
            nutritionPieChart.animateY(1000);
            nutritionPieChart.getLegend().setEnabled(true);
            nutritionPieChart.getLegend().setTextSize(12f);
            nutritionPieChart.invalidate();

            nutritionPieChart.setVisibility(View.VISIBLE);
        } else {
            nutritionPieChart.setVisibility(View.GONE);
        }
    }
}