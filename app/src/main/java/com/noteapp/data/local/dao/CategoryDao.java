package com.noteapp.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.noteapp.data.local.entity.Category;

import java.util.List;

@Dao
public interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY sort_order ASC")
    LiveData<List<Category>> getAllCategories();

    @Query("SELECT * FROM categories WHERE id = :id")
    LiveData<Category> getCategoryById(long id);

    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    Category getCategoryByNameSync(String name);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertCategory(Category category);

    @Update
    void updateCategory(Category category);

    @Delete
    void deleteCategory(Category category);

    @Query("DELETE FROM categories WHERE id = :id")
    void deleteCategoryById(long id);

    @Query("SELECT COUNT(*) FROM categories")
    LiveData<Integer> getCategoryCount();

    @Query("SELECT COUNT(*) FROM categories")
    int getCategoryCountSync();
}
