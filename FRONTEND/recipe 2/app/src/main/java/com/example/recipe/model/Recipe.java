package com.example.recipe.model;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class Recipe {

    // --- THUỘC TÍNH DINH DƯỠNG ---
    @SerializedName("calories")
    private Integer calories;

    @SerializedName("fat_grams")
    private Double fatGrams;

    @SerializedName("protein_grams")
    private Double proteinGrams;

    @SerializedName("fiber_grams")
    private Double fiberGrams;



    // ----------------------------------------------------

    @SerializedName("difficulty") private String difficulty;
    @SerializedName("cookMinutes") private int cookMinutes;
    @SerializedName("servings") private int servings;
    @SerializedName("category") private String category;

    @SerializedName("cuisine") private String cuisine;
    @SerializedName("prepMinutes") private int prepMinutes;
    @SerializedName("slug") private String slug; // Nếu API cần Slug

    @SerializedName("id") private int id;
    @SerializedName("title") private String title;
    @SerializedName("ingredients") private String ingredients;
    @SerializedName("steps") private String steps;
    @SerializedName("imageUrl") private String imageUrl;
    @SerializedName("notes") private String notes;

    // --- GETTERS ---
    public int getServings() { return servings; }
    public int getCookMinutes() { return cookMinutes; }

    public Integer getCalories() { return calories; }
    public Double getFatGrams() { return fatGrams; }
    public Double getProteinGrams() { return proteinGrams; }
    public Double getFiberGrams() { return fiberGrams; }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getImageUrl() { return imageUrl; }
    public String getSteps() { return steps; }
    public String getNotes() { return notes; }
    public String getDifficulty() { return difficulty; }
    public String getCategory() { return category; }
    public String getIngredients() { return ingredients; }

    // --- IngredientItem ---
    public static class IngredientItem {
        @SerializedName("qty") private String qty;
        @SerializedName("name") private String name;

        public IngredientItem(String qty, String name) {
            this.qty = qty;
            this.name = name;
        }

        public String getDisplay() { return qty + " " + name; }
    }

    // --- Hàm parse / hiển thị nguyên liệu ---
    public List<IngredientItem> getIngredientsList(){
        try {
            return new Gson().fromJson(ingredients, new TypeToken<List<IngredientItem>>(){}.getType());
        } catch (Exception e) { return null; }
    }

    public String getShortIngredients(){
        List<IngredientItem> list = getIngredientsList();
        if (list == null) return "";
        int n = Math.min(3, list.size());
        StringBuilder b = new StringBuilder();
        for (int i=0; i<n; i++) {
            if (i>0) b.append(", ");
            b.append(list.get(i).getDisplay());
        }
        return b.toString();
    }

    public String getIngredientsText(){
        List<IngredientItem> list = getIngredientsList();
        if (list == null) return "";
        StringBuilder b = new StringBuilder();
        for (IngredientItem item : list){
            b.append("• ").append(item.getDisplay()).append("\n");
        }
        return b.toString();
    }

    // --- Hàm convert từ text thành JSON string cho server ---
    // inputText: mỗi nguyên liệu 1 dòng, format "số lượng tên nguyên liệu"
    public void setIngredientsFromText(String inputText){
        String[] lines = inputText.split("\\n");
        JsonArray jsonArray = new JsonArray();

        for(String line : lines){
            line = line.trim();
            if(line.isEmpty()) continue;

            int firstSpace = line.indexOf(' ');
            String qty = "";
            String name = line;
            if(firstSpace > 0){
                qty = line.substring(0, firstSpace).trim();
                name = line.substring(firstSpace+1).trim();
            }

            JsonObject obj = new JsonObject();
            obj.addProperty("qty", qty);
            obj.addProperty("name", name);

            jsonArray.add(obj);
        }

        // Chuyển JsonArray thành string JSON 1 lần duy nhất
        this.ingredients = new Gson().toJson(jsonArray);
    }

    public void setStepsFromText(String inputText){
        if (inputText == null || inputText.trim().isEmpty()) {
            this.steps = "[]";
            return;
        }

        // Tách các dòng
        String[] lines = inputText.split("\\n");
        List<String> list = new ArrayList<>();
        for(String line : lines){
            line = line.trim();
            if(!line.isEmpty()) {
                list.add(line);
            }
        }

        // Chuyển List<String> thành chuỗi JSON
        // Cần đảm bảo trường 'steps' trong Recipe.java đã được khai báo
        this.steps = new Gson().toJson(list);
    }


    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setCategory(String category) { this.category = category; }
    public void setCookMinutes(int cookMinutes) { this.cookMinutes = cookMinutes; }
    public void setServings(int servings) { this.servings = servings; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setSteps(String steps) { this.steps = steps; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    public void setCuisine(String cuisine) { this.cuisine = cuisine; }
    public void setPrepMinutes(int prepMinutes) { this.prepMinutes = prepMinutes; }
    public void setSlug(String slug) { this.slug = slug; }

}
