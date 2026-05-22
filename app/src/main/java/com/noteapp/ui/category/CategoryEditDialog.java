package com.noteapp.ui.category;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.noteapp.R;
import com.noteapp.data.repository.NoteViewModelFactory;
import com.noteapp.ui.main.MainViewModel;

public class CategoryEditDialog extends DialogFragment {

    private static final String ARG_NAME = "name";
    private static final String ARG_COLOR = "color";
    private static final String ARG_ID = "id";

    private MainViewModel viewModel;
    private TextInputEditText etName;
    private int selectedColor = 0xFF2196F3;
    private long categoryId = -1;

    public static CategoryEditDialog newInstance(String name, int color, long id) {
        CategoryEditDialog dialog = new CategoryEditDialog();
        Bundle args = new Bundle();
        args.putString(ARG_NAME, name);
        args.putInt(ARG_COLOR, color);
        args.putLong(ARG_ID, id);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity(),
                new NoteViewModelFactory(requireActivity().getApplication()))
                .get(MainViewModel.class);

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_category_edit, null);
        etName = view.findViewById(R.id.etCategoryName);

        if (getArguments() != null) {
            String name = getArguments().getString(ARG_NAME);
            if (name != null) etName.setText(name);
            selectedColor = getArguments().getInt(ARG_COLOR, selectedColor);
            categoryId = getArguments().getLong(ARG_ID, -1);
        }

        String title = categoryId > 0 ? "编辑分类" : "添加分类";

        return new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(view)
                .setPositiveButton("确定", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(getContext(), "分类名称不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (categoryId > 0) {
                        com.noteapp.data.local.entity.Category cat =
                                new com.noteapp.data.local.entity.Category(name, selectedColor, 0);
                        cat.setId(categoryId);
                        viewModel.updateCategory(cat);
                    } else {
                        viewModel.addCategory(name, selectedColor);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
    }
}
