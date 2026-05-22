package com.noteapp.ui.editor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.noteapp.R;
import com.noteapp.data.local.entity.ImageAttachment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AttachmentAdapter extends RecyclerView.Adapter<AttachmentAdapter.ViewHolder> {

    private List<ImageAttachment> attachments = new ArrayList<>();
    private Context context;
    private OnAddImageListener addImageListener;

    public interface OnAddImageListener {
        void onAddImage();
    }

    public AttachmentAdapter(Context context, OnAddImageListener listener) {
        this.context = context;
        this.addImageListener = listener;
    }

    public void setAttachments(List<ImageAttachment> attachments) {
        this.attachments = attachments != null ? attachments : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_image_attachment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ImageAttachment attachment = attachments.get(position);
        Glide.with(context)
                .load(new File(attachment.getFilePath()))
                .centerCrop()
                .override(200, 200)
                .into(holder.ivThumb);

        holder.ivDelete.setOnClickListener(v -> {
            attachments.remove(position);
            notifyItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return attachments.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        ImageButton ivDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}
