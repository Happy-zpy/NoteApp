package com.noteapp.ui.category;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.noteapp.R;

public class ColorAdapter extends RecyclerView.Adapter<ColorAdapter.ColorViewHolder> {

    private final int[] colors;
    private int selectedColor;
    private final OnColorSelectedListener listener;

    public interface OnColorSelectedListener {
        void onColorSelected(int color);
    }

    public ColorAdapter(int[] colors, int selectedColor, OnColorSelectedListener listener) {
        this.colors = colors;
        this.selectedColor = selectedColor;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ColorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_color, parent, false);
        return new ColorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ColorViewHolder holder, int position) {
        int color = colors[position];
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        drawable.setSize(40, 40);
        holder.ivColor.setBackground(drawable);

        // Show check mark if selected
        holder.ivCheck.setVisibility(color == selectedColor ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            selectedColor = color;
            listener.onColorSelected(color);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return colors.length;
    }

    static class ColorViewHolder extends RecyclerView.ViewHolder {
        ImageView ivColor, ivCheck;

        ColorViewHolder(@NonNull View itemView) {
            super(itemView);
            ivColor = itemView.findViewById(R.id.ivColor);
            ivCheck = itemView.findViewById(R.id.ivCheck);
        }
    }
}
