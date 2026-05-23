package com.noteapp.ui.folder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.noteapp.R;
import com.noteapp.data.model.NoteWithCategory;
import com.noteapp.data.repository.NoteRepository;
import com.noteapp.ui.editor.EditorActivity;
import com.noteapp.ui.main.adapter.NoteAdapter;

import java.util.List;

public class FolderNotesActivity extends AppCompatActivity {

    private NoteRepository noteRepo;
    private RecyclerView recyclerView;
    private View emptyState;
    private NoteAdapter adapter;
    private long folderId;
    private String folderName;
    private long folderCategoryId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folder_notes);

        folderId = getIntent().getLongExtra("folderId", -1);
        folderName = getIntent().getStringExtra("folderName");
        folderCategoryId = getIntent().getLongExtra("folderCategoryId", -1);

        noteRepo = new NoteRepository(getApplication());

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(folderName != null ? folderName : "笔记夹");
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerView);
        emptyState = findViewById(R.id.emptyState);

        adapter = new NoteAdapter(new NoteAdapter.OnItemClickListener() {
            @Override
            public void onNoteClick(NoteWithCategory note) {
                Intent intent = new Intent(FolderNotesActivity.this, EditorActivity.class);
                intent.putExtra("noteId", note.getNote().getId());
                intent.putExtra("folderId", folderId);
                intent.putExtra("folderCategoryId", folderCategoryId);
                startActivity(intent);
            }
            @Override
            public void onFolderClick(com.noteapp.data.local.entity.NoteFolder folder) {}

            @Override
            public void onNoteLongClick(NoteWithCategory note) {
                noteRepo.toggleCompleted(note.getNote());
            }

            @Override
            public void onReminderClick(NoteWithCategory note) {
                com.noteapp.util.ReminderHelper.cancelReminder(FolderNotesActivity.this, note.getNote().getId());
                noteRepo.cancelReminder(note.getNote());
                Toast.makeText(FolderNotesActivity.this, "提醒已取消", Toast.LENGTH_SHORT).show();
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        findViewById(R.id.fabAddNote).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditorActivity.class);
            intent.putExtra("noteId", -1L);
            intent.putExtra("folderId", folderId);
            intent.putExtra("folderCategoryId", folderCategoryId);
            startActivity(intent);
        });

        loadNotes();
        setupSwipeToDelete();
    }

    private void loadNotes() {
        LiveData<List<NoteWithCategory>> notes = noteRepo.getNotesByFolder(folderId);
        notes.observe(this, list -> {
            if (list == null || list.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                adapter.setData(null, list);
            }
        });
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getAdapterPosition();
                NoteWithCategory deleted = adapter.getNoteAt(pos);
                adapter.removeAt(pos);
                Snackbar.make(recyclerView, R.string.note_deleted, Snackbar.LENGTH_LONG)
                        .setAction(R.string.undo, v -> {
                            noteRepo.restoreNote(deleted.getNote());
                            adapter.restoreAt(pos, deleted);
                        })
                        .addCallback(new Snackbar.Callback() {
                            @Override
                            public void onDismissed(Snackbar sb, int event) {
                                if (event != DISMISS_EVENT_ACTION) noteRepo.deleteNote(deleted);
                            }
                        }).show();
            }
        }).attachToRecyclerView(recyclerView);
    }
}
