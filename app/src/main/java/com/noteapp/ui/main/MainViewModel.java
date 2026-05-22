package com.noteapp.ui.main;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.noteapp.data.local.entity.Category;
import com.noteapp.data.repository.CategoryRepository;

import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private final CategoryRepository categoryRepo;
    private final LiveData<List<Category>> allCategories;

    public MainViewModel(Application application) {
        super(application);
        categoryRepo = new CategoryRepository(application);
        allCategories = categoryRepo.getAllCategories();
    }

    public LiveData<List<Category>> getAllCategories() {
        return allCategories;
    }

    public void addCategory(String name, int color) {
        Category existing = categoryRepo.getCategoryByNameSync(name);
        if (existing != null) return;

        List<Category> current = allCategories.getValue();
        int sortOrder = current != null ? current.size() + 1 : 1;
        Category category = new Category(name, color, sortOrder);
        categoryRepo.insertCategory(category);
    }

    public void updateCategory(Category category) {
        categoryRepo.updateCategory(category);
    }

    public void deleteCategory(Category category) {
        categoryRepo.deleteCategory(category);
    }
}
