package com.noteapp.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.noteapp.data.local.AppDatabase;
import com.noteapp.data.local.dao.CategoryDao;
import com.noteapp.data.local.entity.Category;

import java.util.List;

public class CategoryRepository {
    private final CategoryDao categoryDao;

    public CategoryRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.categoryDao = db.categoryDao();
    }

    public LiveData<List<Category>> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    public LiveData<Category> getCategoryById(long id) {
        return categoryDao.getCategoryById(id);
    }

    public Category getCategoryByNameSync(String name) {
        return categoryDao.getCategoryByNameSync(name);
    }

    public long insertCategory(Category category) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.insertCategory(category);
        });
        return 0;
    }

    public void updateCategory(Category category) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.updateCategory(category);
        });
    }

    public void deleteCategory(Category category) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.deleteCategory(category);
        });
    }
}
