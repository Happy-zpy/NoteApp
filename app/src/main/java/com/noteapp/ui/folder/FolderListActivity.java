package com.noteapp.ui.folder;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.noteapp.R;
import com.noteapp.data.local.entity.Category;
import com.noteapp.data.local.entity.NoteFolder;
import com.noteapp.data.repository.CategoryRepository;
import com.noteapp.data.repository.FolderRepository;
import com.noteapp.data.repository.NoteViewModelFactory;
import com.noteapp.ui.editor.EditorActivity;

import java.util.ArrayList;
import java.util.List;

public class FolderListActivity extends AppCompatActivity {

    private FolderRepository folderRepo;
    private CategoryRepository categoryRepo;
    private RecyclerView recyclerView;
    private FolderAdapter adapter;
    private List<Category> categories = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folder_list);

        folderRepo = new FolderRepository(getApplication());
        categoryRepo = new CategoryRepository(getApplication());

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FolderAdapter();
        recyclerView.setAdapter(adapter);

        findViewById(R.id.fabAddFolder).setOnClickListener(v -> showCreateFolderDialog());

        categoryRepo.getAllCategories().observe(this, cats -> {
            categories.clear();
            if (cats != null) categories.addAll(cats);
        });

        folderRepo.getAllFolders().observe(this, folders -> {
            adapter.setFolders(folders != null ? folders : new ArrayList<>());
        });
    }

    private void showCreateFolderDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_create_folder, null);
        EditText etName = view.findViewById(R.id.etFolderName);
        Spinner spinner = view.findViewById(R.id.spinnerCategory);

        List<String> names = new ArrayList<>();
        names.add("无分类");
        for (Category c : categories) names.add(c.getName());
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, names);
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spAdapter);

        new MaterialAlertDialogBuilder(this)
                .setTitle("创建笔记夹")
                .setView(view)
                .setPositiveButton("创建", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "名称不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int idx = spinner.getSelectedItemPosition();
                    Long catId = null;
                    if (idx > 0 && idx - 1 < categories.size()) {
                        catId = categories.get(idx - 1).getId();
                    }
                    folderRepo.insertFolder(new NoteFolder(name, catId));
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.VH> {
        private List<NoteFolder> folders = new ArrayList<>();

        void setFolders(List<NoteFolder> folders) {
            this.folders = folders;
            notifyDataSetChanged();
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            NoteFolder f = folders.get(pos);
            h.text1.setText("📁 " + f.getName());
            h.text2.setText("点击打开 | 长按删除");
            h.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(FolderListActivity.this, FolderNotesActivity.class);
                intent.putExtra("folderId", f.getId());
                intent.putExtra("folderName", f.getName());
                intent.putExtra("folderCategoryId", f.getCategoryId() != null ? f.getCategoryId() : -1L);
                startActivity(intent);
            });
            h.itemView.setOnLongClickListener(v -> {
                new MaterialAlertDialogBuilder(FolderListActivity.this)
                        .setTitle("删除笔记夹")
                        .setMessage("笔记夹内的笔记将变为未分类")
                        .setPositiveButton("删除", (d, w) -> folderRepo.deleteFolder(f))
                        .setNegativeButton("取消", null)
                        .show();
                return true;
            });
        }

        @Override public int getItemCount() { return folders.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView text1, text2;
            VH(View v) {
                super(v);
                text1 = v.findViewById(android.R.id.text1);
                text2 = v.findViewById(android.R.id.text2);
            }
        }
    }
}
