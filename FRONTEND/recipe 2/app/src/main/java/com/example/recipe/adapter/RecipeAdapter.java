package com.example.recipe.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.recipe.R;
import com.example.recipe.model.Recipe;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {
    List<Recipe> data;
    OnItemClick listener;

    public interface OnItemClick { void onItemClick(Recipe r); }

    public RecipeAdapter(List<Recipe> data, OnItemClick listener){
        this.data=data; this.listener=listener;
    }

    public void setData(List<Recipe> d){ this.data=d; notifyDataSetChanged(); }

    @NonNull @Override public RecipeViewHolder onCreateViewHolder(ViewGroup parent, int viewType){
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(v);
    }

    @Override public void onBindViewHolder(@NonNull RecipeViewHolder holder, int pos){
        Recipe r = data.get(pos);

        holder.tvTitle.setText(r.getTitle());
        holder.tvIngredients.setText(r.getShortIngredients());

        if (r.getNotes() != null && !r.getNotes().trim().isEmpty()) {
            holder.tvNotes.setVisibility(View.VISIBLE);
            holder.tvNotes.setText(r.getNotes());
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        holder.tvServings.setText("👨‍👩‍👧‍👦 " + r.getServings() + " Người");
        int cookTime = r.getCookMinutes();

        if (cookTime > 0) {
            holder.tvCookMinutes.setText("⏰ " + cookTime + " Phút");
            holder.tvCookMinutes.setVisibility(View.VISIBLE);
        } else {
            holder.tvCookMinutes.setVisibility(View.GONE);
        }

        if (r.getCalories() != null && r.getCalories() > 0) {
            holder.tvCalories.setText("🔥 " + r.getCalories() + " Kcal");
            holder.tvCalories.setVisibility(View.VISIBLE);
        } else {
            holder.tvCalories.setVisibility(View.GONE);
        }

        String categoryText = r.getCategory();
        holder.tvCategory.setText(categoryText);

        Glide.with(holder.itemView.getContext()).load(r.getImageUrl()).into(holder.imgThumb);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(r));
    }

    @Override public int getItemCount(){ return data==null?0:data.size(); }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        ImageView imgThumb;
        TextView tvTitle, tvIngredients, tvNotes;
        TextView tvServings, tvCategory, tvCookMinutes, tvCalories;

        RecipeViewHolder(View v){
            super(v);
            imgThumb = v.findViewById(R.id.imgThumb);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvIngredients = v.findViewById(R.id.tvIngredients);

            tvNotes = v.findViewById(R.id.tvNotes);

            tvServings = v.findViewById(R.id.tvServings);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvCookMinutes = v.findViewById(R.id.tvCookMinutes);

            tvCalories = v.findViewById(R.id.tvCalories);
        }
    }
}