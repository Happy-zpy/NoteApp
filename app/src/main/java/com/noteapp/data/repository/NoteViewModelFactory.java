package com.noteapp.data.repository;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.noteapp.ui.editor.EditorViewModel;
import com.noteapp.ui.main.MainViewModel;
import com.noteapp.ui.search.SearchViewModel;

public class NoteViewModelFactory implements ViewModelProvider.Factory {
    private final Application application;

    public NoteViewModelFactory(Application application) {
        this.application = application;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass == MainViewModel.class) {
            return (T) new MainViewModel(application);
        }
        if (modelClass == EditorViewModel.class) {
            return (T) new EditorViewModel(application);
        }
        if (modelClass == SearchViewModel.class) {
            return (T) new SearchViewModel(application);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass);
    }
}
