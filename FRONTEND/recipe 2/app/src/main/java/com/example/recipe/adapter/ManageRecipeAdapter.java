package com.example.recipe.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.recipe.R;
import com.example.recipe.model.Recipe;

import java.util.List;

public class ManageRecipeAdapter extends RecyclerView.Adapter<ManageRecipeAdapter.ViewHolder> {

    private List<Recipe> data;
    private OnItemAction listener;

    public interface OnItemAction {
        void onDeleteClick(Recipe recipe);
        void onEditClick(Recipe recipe);
    }

    public ManageRecipeAdapter(List<Recipe> data, OnItemAction listener) {
        this.data = data;
        this.listener = listener;
    }

    public void setData(List<Recipe> data) {
        this.data = data;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_manage_recipe, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe r = data.get(position);
        holder.tvTitle.setText(r.getTitle());
        holder.tvNotes.setText(r.getNotes());
        holder.tvServings.setText("👨‍👩‍👧‍👦 " + r.getServings() + " Người");
        holder.tvCategory.setText("🍜 " + r.getCategory());
        holder.tvCookMinutes.setText("⏰ " + r.getCookMinutes() + " Phút");
        Glide.with(holder.imgThumb.getContext())
                .load(r.getImageUrl())
                .into(holder.imgThumb);

        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(r));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(r));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgThumb;
        TextView tvTitle, tvNotes, tvServings, tvCategory, tvCookMinutes;
        Button btnDelete, btnEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgThumb = itemView.findViewById(R.id.imgThumb);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            tvServings = itemView.findViewById(R.id.tvServings);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvCookMinutes = itemView.findViewById(R.id.tvCookMinutes);
            btnDelete = itemView.findViewById(R.id.btnDeleteRecipe);
            btnEdit = itemView.findViewById(R.id.btnEditRecipe); // bind nút sửa
        }
    }
}
