package com.noteapp.ui.main;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.noteapp.R;
import com.noteapp.data.local.entity.Category;
import com.noteapp.data.local.entity.NoteFolder;
import com.noteapp.data.repository.FolderRepository;
import com.noteapp.data.repository.NoteViewModelFactory;
import com.noteapp.ui.category.CategoryListDialog;
import com.noteapp.ui.editor.EditorActivity;
import com.noteapp.ui.main.adapter.CategoryPagerAdapter;
import com.noteapp.ui.search.SearchActivity;
import com.noteapp.ui.folder.FolderListActivity;

import java.util.ArrayList;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private MainViewModel viewModel;
    private CategoryPagerAdapter adapter;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private final List<Category> categories = new ArrayList<>();

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS);
        }

        setSupportActionBar(findViewById(R.id.toolbar));

        viewModel = new ViewModelProvider(this,
                new NoteViewModelFactory(getApplication()))
                .get(MainViewModel.class);

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);

        adapter = new CategoryPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Manual tab management (not TabLayoutMediator) for dynamic category support
        viewModel.getAllCategories().observe(this, cats -> {
            categories.clear();
            if (cats != null) {
                categories.addAll(cats);
            }
            adapter.setCategories(categories);
            adapter.notifyDataSetChanged();

            // Rebuild tabs
            tabLayout.removeAllTabs();
            tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_all));
            for (Category cat : categories) {
                tabLayout.addTab(tabLayout.newTab().setText(cat.getName()));
            }
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                TabLayout.Tab tab = tabLayout.getTabAt(position);
                if (tab != null && !tab.isSelected()) tab.select();
            }
        });

        findViewById(R.id.fabAddNote).setOnClickListener(v -> {
            long catId = -1;
            int pos = viewPager.getCurrentItem();
            if (pos > 0 && pos - 1 < categories.size()) {
                catId = categories.get(pos - 1).getId();
            }
            Intent intent = new Intent(this, EditorActivity.class);
            intent.putExtra("noteId", -1L);
            intent.putExtra("categoryId", catId);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Log.d("MainActivity", "Menu clicked: " + item.getItemId() + " title=" + item.getTitle());
        if (item.getItemId() == R.id.action_search) {
            startActivity(new Intent(this, SearchActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_manage_categories) {
            new CategoryListDialog().show(getSupportFragmentManager(), "categories");
            return true;
        } else if (item.getItemId() == R.id.action_folders) {
            showCreateFolderDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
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
                    new FolderRepository(getApplication()).insertFolder(
                            new NoteFolder(name, catId));
                    Toast.makeText(this, "笔记夹已创建", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
