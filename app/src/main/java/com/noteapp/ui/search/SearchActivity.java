package com.noteapp.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.noteapp.R;
import com.noteapp.data.local.entity.NoteFolder;
import com.noteapp.data.model.NoteWithCategory;
import com.noteapp.data.repository.NoteViewModelFactory;
import com.noteapp.ui.editor.EditorActivity;
import com.noteapp.ui.main.adapter.NoteAdapter;

public class SearchActivity extends AppCompatActivity {

    private SearchViewModel viewModel;
    private SearchView searchView;
    private RecyclerView recyclerView;
    private View emptyState;
    private ProgressBar loadingIndicator;
    private NoteAdapter adapter;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        viewModel = new ViewModelProvider(this,
                new NoteViewModelFactory(getApplication()))
                .get(SearchViewModel.class);

        initViews();
        setupToolbar();
        observeResults();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        emptyState = findViewById(R.id.emptyState);
        loadingIndicator = findViewById(R.id.loadingIndicator);

        adapter = new NoteAdapter(new NoteAdapter.OnItemClickListener() {
            @Override
            public void onNoteClick(NoteWithCategory note) {
                Intent intent = new Intent(SearchActivity.this, EditorActivity.class);
                intent.putExtra("noteId", note.getNote().getId());
                startActivity(intent);
            }
            @Override
            public void onFolderClick(com.noteapp.data.local.entity.NoteFolder folder) {}

            @Override
            public void onNoteLongClick(NoteWithCategory note) {}

            @Override
            public void onReminderClick(NoteWithCategory note) {}
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupToolbar() {
        searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                viewModel.setQuery(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                handler.removeCallbacks(searchRunnable);
                searchRunnable = () -> viewModel.setQuery(newText);
                handler.postDelayed(searchRunnable, 300);
                return true;
            }
        });
    }

    private void observeResults() {
        viewModel.getSearchResults().observe(this, notes -> {
            loadingIndicator.setVisibility(View.GONE);
            if (notes == null || notes.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
                adapter.setData(null, notes);
            }
        });
    }
}
