package com.noteapp.ui.main.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.noteapp.data.local.entity.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryPagerAdapter extends FragmentStateAdapter {
    private List<Category> categories = new ArrayList<>();

    public CategoryPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories != null ? categories : new ArrayList<>();
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return NotesFragment.newInstance(null);
        }
        return NotesFragment.newInstance(categories.get(position - 1).getId());
    }

    @Override
    public int getItemCount() {
        return 1 + categories.size();
    }

    @Override
    public long getItemId(int position) {
        if (position == 0) return 0;
        return categories.get(position - 1).getId();
    }

    @Override
    public boolean containsItem(long itemId) {
        if (itemId == 0) return true;
        for (Category c : categories) {
            if (c.getId() == itemId) return true;
        }
        return false;
    }
}
