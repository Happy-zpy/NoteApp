package com.noteapp.ui.main.adapter;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.noteapp.R;
import com.noteapp.data.local.entity.NoteFolder;
import com.noteapp.data.model.NoteWithCategory;
import com.noteapp.data.repository.FolderRepository;
import com.noteapp.data.repository.NoteRepository;
import com.noteapp.ui.editor.EditorActivity;
import com.noteapp.ui.folder.FolderNotesActivity;
import com.noteapp.util.ReminderHelper;

import java.util.ArrayList;
import java.util.List;

public class NotesFragment extends Fragment {
    private static final String ARG_CATEGORY_ID = "category_id";

    private NoteRepository noteRepo;
    private FolderRepository folderRepo;
    private RecyclerView recyclerView;
    private View emptyState;
    private View loadingIndicator;
    private NoteAdapter adapter;

    private final List<NoteFolder> currentFolders = new ArrayList<>();
    private final List<NoteWithCategory> currentNotes = new ArrayList<>();

    public static NotesFragment newInstance(Long categoryId) {
        NotesFragment fragment = new NotesFragment();
        Bundle args = new Bundle();
        if (categoryId != null) args.putLong(ARG_CATEGORY_ID, categoryId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        noteRepo = new NoteRepository(requireActivity().getApplication());
        folderRepo = new FolderRepository(requireActivity().getApplication());

        recyclerView = view.findViewById(R.id.recyclerView);
        emptyState = view.findViewById(R.id.emptyState);
        loadingIndicator = view.findViewById(R.id.loadingIndicator);

        adapter = new NoteAdapter(new NoteAdapter.OnItemClickListener() {
            @Override
            public void onNoteClick(NoteWithCategory note) {
                Intent intent = new Intent(getActivity(), EditorActivity.class);
                intent.putExtra("noteId", note.getNote().getId());
                startActivity(intent);
            }

            @Override
            public void onFolderClick(NoteFolder folder) {
                Intent intent = new Intent(getActivity(), FolderNotesActivity.class);
                intent.putExtra("folderId", folder.getId());
                intent.putExtra("folderName", folder.getName());
                intent.putExtra("folderCategoryId",
                        folder.getCategoryId() != null ? folder.getCategoryId() : -1L);
                startActivity(intent);
            }

            @Override
            public void onNoteLongClick(NoteWithCategory note) {
                noteRepo.toggleCompleted(note.getNote());
            }

            @Override
            public void onReminderClick(NoteWithCategory note) {
                ReminderHelper.cancelReminder(requireContext(), note.getNote().getId());
                noteRepo.cancelReminder(note.getNote());
                Toast.makeText(getContext(), "提醒已取消", Toast.LENGTH_SHORT).show();
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        setupSwipeToDelete();
        loadData();
    }

    private void loadData() {
        Long categoryId = null;
        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_CATEGORY_ID)) {
            categoryId = args.getLong(ARG_CATEGORY_ID);
        }

        loadingIndicator.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);

        // Load folders
        LiveData<List<NoteFolder>> folderList;
        if (categoryId == null) {
            folderList = folderRepo.getAllFolders();
        } else {
            folderList = folderRepo.getFoldersByCategory(categoryId);
        }
        folderList.observe(getViewLifecycleOwner(), folders -> {
            currentFolders.clear();
            if (folders != null) currentFolders.addAll(folders);
            refreshData();
        });

        // Load notes
        LiveData<List<NoteWithCategory>> noteList;
        if (categoryId == null) {
            noteList = noteRepo.getAllNotes();
        } else {
            noteList = noteRepo.getNotesByCategory(categoryId);
        }
        noteList.observe(getViewLifecycleOwner(), notes -> {
            currentNotes.clear();
            if (notes != null) currentNotes.addAll(notes);
            refreshData();
        });
    }

    private void refreshData() {
        adapter.setData(currentFolders, currentNotes);
        loadingIndicator.setVisibility(View.GONE);
        boolean empty = currentFolders.isEmpty() && currentNotes.isEmpty();
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) { return false; }

            @Override
            public int getSwipeDirs(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
                // Only allow swipe for notes, not folders
                if (vh instanceof NoteAdapter.FolderHolder) return 0;
                return super.getSwipeDirs(rv, vh);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getAdapterPosition();
                NoteWithCategory deleted = adapter.getNoteAt(pos);
                if (deleted == null) return;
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
