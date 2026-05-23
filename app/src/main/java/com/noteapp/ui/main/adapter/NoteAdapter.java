package com.noteapp.ui.main.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.noteapp.R;
import com.noteapp.data.local.entity.NoteFolder;
import com.noteapp.data.model.NoteWithCategory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoteAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_NOTE = 0;
    private static final int TYPE_FOLDER = 1;

    private final List<Object> items = new ArrayList<>();
    private final OnItemClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());

    public interface OnItemClickListener {
        void onNoteClick(NoteWithCategory note);
        void onFolderClick(NoteFolder folder);
        void onNoteLongClick(NoteWithCategory note);
        void onReminderClick(NoteWithCategory note);
    }

    public NoteAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<NoteFolder> folders, List<NoteWithCategory> notes) {
        items.clear();
        if (folders != null) {
            for (NoteFolder f : folders) items.add(f);
        }
        if (notes != null) {
            for (NoteWithCategory n : notes) items.add(n);
        }
        notifyDataSetChanged();
    }

    public NoteWithCategory getNoteAt(int position) {
        Object obj = items.get(position);
        return obj instanceof NoteWithCategory ? (NoteWithCategory) obj : null;
    }

    public void removeAt(int position) {
        items.remove(position);
        notifyItemRemoved(position);
    }

    public void restoreAt(int position, NoteWithCategory note) {
        items.add(position, note);
        notifyItemInserted(position);
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof NoteFolder ? TYPE_FOLDER : TYPE_NOTE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_FOLDER) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_note, parent, false);
            return new FolderHolder(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_note, parent, false);
            return new NoteHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object obj = items.get(position);
        if (holder instanceof FolderHolder && obj instanceof NoteFolder) {
            ((FolderHolder) holder).bind((NoteFolder) obj);
        } else if (holder instanceof NoteHolder && obj instanceof NoteWithCategory) {
            ((NoteHolder) holder).bind((NoteWithCategory) obj);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class NoteHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSnippet, tvDate, tvCategory, tvReminder;
        ImageView ivHasImage, ivLock;

        NoteHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSnippet = v.findViewById(R.id.tvSnippet);
            tvDate = v.findViewById(R.id.tvDate);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvReminder = v.findViewById(R.id.tvReminder);
            ivHasImage = v.findViewById(R.id.ivHasImage);
            ivLock = v.findViewById(R.id.ivLock);
        }

        void bind(NoteWithCategory item) {
            String title = item.getNote().getTitle();
            tvTitle.setText(title != null && !title.isEmpty() ? title : "无标题");
            String content = item.getNote().getContent();
            tvSnippet.setText(item.getNote().isEncrypted() ? "[🔒 加密内容]" : (content != null ? content : ""));
            tvDate.setText(dateFormat.format(new Date(item.getNote().getUpdatedAt())));

            String catName = item.getCategoryName();
            if (catName != null) {
                tvCategory.setText(catName);
                tvCategory.setVisibility(View.VISIBLE);
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(24f);
                bg.setColor(item.getCategoryColor());
                tvCategory.setBackground(bg);
            } else {
                tvCategory.setVisibility(View.GONE);
            }

            ivHasImage.setVisibility(item.hasImages() ? View.VISIBLE : View.GONE);
            ivLock.setVisibility(item.getNote().isEncrypted() ? View.VISIBLE : View.GONE);

            if (item.getNote().hasReminder()) {
                tvReminder.setText("⏰ " + dateFormat.format(new Date(item.getNote().getReminderTime())));
                tvReminder.setVisibility(View.VISIBLE);
                tvReminder.setOnClickListener(v -> listener.onReminderClick(item));
            } else {
                tvReminder.setVisibility(View.GONE);
            }

            boolean isWork = "Work".equals(catName);
            if (isWork && item.getNote().isCompleted()) {
                itemView.setBackgroundColor(0xFFE0E0E0);
                tvTitle.setText(tvTitle.getText() + " ✓");
            } else {
                itemView.setBackgroundColor(0xFFFFFFFF);
            }

            itemView.setOnClickListener(v -> listener.onNoteClick(item));
            itemView.setOnLongClickListener(v -> {
                if (isWork) {
                    listener.onNoteLongClick(item);
                    return true;
                }
                return false;
            });
        }
    }

    public class FolderHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSnippet, tvDate, tvCategory;
        ImageView ivHasImage, ivLock;

        FolderHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSnippet = v.findViewById(R.id.tvSnippet);
            tvDate = v.findViewById(R.id.tvDate);
            tvCategory = v.findViewById(R.id.tvCategory);
            ivHasImage = v.findViewById(R.id.ivHasImage);
            ivLock = v.findViewById(R.id.ivLock);
        }

        void bind(NoteFolder folder) {
            tvTitle.setText("📁 " + folder.getName());
            tvSnippet.setText("笔记夹");
            tvDate.setText(dateFormat.format(new Date(folder.getCreatedAt())));
            tvCategory.setVisibility(View.GONE);
            ivHasImage.setVisibility(View.GONE);
            ivLock.setVisibility(View.GONE);
            itemView.setOnClickListener(v -> listener.onFolderClick(folder));
        }
    }
}
