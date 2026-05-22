package com.noteapp.ui.search;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.noteapp.data.model.NoteWithCategory;
import com.noteapp.data.repository.NoteRepository;

import java.util.List;

public class SearchViewModel extends AndroidViewModel {
    private final NoteRepository noteRepo;
    private final MutableLiveData<String> queryLiveData = new MutableLiveData<>();
    private final LiveData<List<NoteWithCategory>> searchResults;

    public SearchViewModel(Application application) {
        super(application);
        noteRepo = new NoteRepository(application);
        searchResults = Transformations.switchMap(queryLiveData, query -> {
            if (query == null || query.trim().isEmpty()) {
                return null;
            }
            return noteRepo.searchNotes(query.trim());
        });
    }

    public void setQuery(String query) {
        queryLiveData.setValue(query);
    }

    public LiveData<List<NoteWithCategory>> getSearchResults() {
        return searchResults;
    }
}
