package com.noteapp.ui.category;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.noteapp.R;
import com.noteapp.data.local.entity.Category;
import com.noteapp.data.repository.CategoryRepository;
import com.noteapp.data.repository.NoteViewModelFactory;
import com.noteapp.ui.main.MainViewModel;

import java.util.ArrayList;
import java.util.List;

public class CategoryListDialog extends DialogFragment {

    private MainViewModel viewModel;
    private CategoryRepository categoryRepo;
    private RecyclerView recyclerView;
    private CategoryListAdapter adapter;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity(),
                new NoteViewModelFactory(requireActivity().getApplication()))
                .get(MainViewModel.class);

        categoryRepo = new CategoryRepository(requireActivity().getApplication());

        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_category_list, null);

        recyclerView = view.findViewById(R.id.recyclerView);
        adapter = new CategoryListAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        loadCategories();

        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.manage_categories)
                .setView(view)
                .setPositiveButton(R.string.add_category, (dialog, which) -> {
                    CategoryEditDialog.newInstance("", 0xFF2196F3, -1)
                            .show(getParentFragmentManager(), "CategoryEdit");
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
    }

    private void loadCategories() {
        categoryRepo.getAllCategories().observe(this, categories -> {
            if (categories != null) {
                adapter.setCategories(categories);
            }
        });
    }

    private class CategoryListAdapter extends RecyclerView.Adapter<CategoryListAdapter.ViewHolder> {

        private List<Category> categories = new ArrayList<>();

        void setCategories(List<Category> categories) {
            this.categories = categories;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Category category = categories.get(position);
            holder.text1.setText(category.getName());
            boolean isWork = "Work".equals(category.getName());
            holder.text2.setText(isWork ? "🔒 默认分类，不可修改" : "长按删除 | 点击编辑");

            holder.itemView.setOnClickListener(v -> {
                if (isWork) {
                    Toast.makeText(getContext(), "Work 分类不可编辑", Toast.LENGTH_SHORT).show();
                    return;
                }
                CategoryEditDialog.newInstance(category.getName(), category.getColor(), category.getId())
                        .show(getParentFragmentManager(), "CategoryEdit");
            });

            holder.itemView.setOnLongClickListener(v -> {
                if (isWork) {
                    Toast.makeText(getContext(), "Work 分类不可删除", Toast.LENGTH_SHORT).show();
                    return true;
                }
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("删除分类")
                        .setMessage(R.string.delete_category_confirm)
                        .setPositiveButton(R.string.delete, (dialog, which) -> {
                            viewModel.deleteCategory(category);
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return categories.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView text1, text2;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}
