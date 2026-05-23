package com.noteapp.ui.editor;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.noteapp.R;
import com.noteapp.data.local.entity.Category;
import com.noteapp.data.local.entity.ImageAttachment;
import com.noteapp.data.local.entity.Note;
import com.noteapp.data.model.NoteWithCategory;
import com.noteapp.data.repository.CategoryRepository;
import com.noteapp.data.repository.NoteRepository;
import com.noteapp.data.repository.NoteViewModelFactory;
import com.noteapp.receiver.NoteReminderReceiver;
import com.noteapp.util.ReminderHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EditorActivity extends AppCompatActivity {

    private EditorViewModel viewModel;
    private EditText etTitle, etContent;
    private TextView tvPreview;
    private ScrollView previewScroll;
    private Spinner spinnerCategory;
    private LinearLayout imageContainer;
    private View imageScroll;
    private View markdownToolbar;

    private NoteRepository noteRepo;
    private CategoryRepository categoryRepo;
    private List<Category> categories = new ArrayList<>();
    private boolean isPreviewMode = false;
    private long noteId;
    private long reminderTime = 0;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    addImageThumbnail(uri, -1);
                    viewModel.addPendingImage(uri);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        NoteReminderReceiver.stopRingtone();

        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        viewModel = new ViewModelProvider(this,
                new NoteViewModelFactory(getApplication()))
                .get(EditorViewModel.class);

        noteRepo = new NoteRepository(getApplication());
        categoryRepo = new CategoryRepository(getApplication());

        noteId = getIntent().getLongExtra("noteId", -1);
        long catId = getIntent().getLongExtra("categoryId", -1);
        viewModel.setCategoryId(catId);

        Long folderId = null;
        if (getIntent().hasExtra("folderId")) {
            folderId = getIntent().getLongExtra("folderId", -1);
            if (folderId == -1) folderId = null;
            viewModel.setFolderId(folderId);
        }

        initViews();
        setupMarkdownToolbar();
        setupCategorySpinner();

        long folderCatId = getIntent().getLongExtra("folderCategoryId", -1);
        if (folderCatId >= 0 && catId < 0) {
            viewModel.setCategoryId(folderCatId);
            spinnerCategory.setVisibility(View.GONE);
        }

        if (noteId >= 0) {
            viewModel.setNoteId(noteId);
            viewModel.getCurrentNote().observe(this, this::populateNote);
            viewModel.getAttachments().observe(this, this::showAttachments);
        }

        viewModel.getSaveSuccess().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                finish();
            }
        });

        viewModel.getToastMessage().observe(this, msg -> {
            if (msg != null) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        viewModel.getRequestPassword().observe(this, action -> {
            if ("decrypt".equals(action)) {
                showDecryptPasswordDialog();
            } else if ("encrypt".equals(action)) {
                showEncryptPasswordDialog();
            }
        });

        viewModel.getDecryptedContent().observe(this, content -> {
            if (content != null) {
                etContent.setText(content);
            }
        });
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        tvPreview = findViewById(R.id.tvPreview);
        previewScroll = findViewById(R.id.previewScroll);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imageContainer = findViewById(R.id.imageContainer);
        imageScroll = findViewById(R.id.imageScroll);
        markdownToolbar = findViewById(R.id.markdownToolbar);

        etContent.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setDirty();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        etTitle.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setDirty();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupMarkdownToolbar() {
        findViewById(R.id.btnBold).setOnClickListener(v -> wrapSelection("**", "**"));
        findViewById(R.id.btnItalic).setOnClickListener(v -> wrapSelection("*", "*"));
        findViewById(R.id.btnHeading).setOnClickListener(v -> wrapSelectionLine("# "));
        findViewById(R.id.btnCode).setOnClickListener(v -> wrapSelection("`", "`"));
        findViewById(R.id.btnList).setOnClickListener(v -> wrapSelectionLine("- "));
    }

    private void wrapSelection(String left, String right) {
        EditText et = etContent;
        int start = et.getSelectionStart();
        int end = et.getSelectionEnd();
        String text = et.getText().toString();

        if (start == end) {
            et.getText().insert(start, left + right);
            et.setSelection(start + left.length());
        } else {
            String selected = text.substring(start, end);
            et.getText().replace(start, end, left + selected + right);
            et.setSelection(start + left.length(), end + left.length());
        }
    }

    private void wrapSelectionLine(String prefix) {
        EditText et = etContent;
        int start = et.getSelectionStart();
        int lineStart = start;
        String text = et.getText().toString();
        while (lineStart > 0 && text.charAt(lineStart - 1) != '\n') lineStart--;
        et.getText().insert(lineStart, prefix);
        et.setSelection(start + prefix.length());
    }

    private void setupCategorySpinner() {
        categoryRepo.getAllCategories().observe(this, cats -> {
            categories.clear();
            categories.add(null);
            if (cats != null) categories.addAll(cats);

            List<String> names = new ArrayList<>();
            names.add("未分类");
            for (int i = 1; i < categories.size(); i++) {
                names.add(categories.get(i).getName());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setAdapter(adapter);

            if (noteId < 0 && viewModel.getCategoryId() >= 0) {
                for (int i = 1; i < categories.size(); i++) {
                    if (categories.get(i).getId() == viewModel.getCategoryId()) {
                        spinnerCategory.setSelection(i);
                        break;
                    }
                }
            }
        });
    }

    private void populateNote(NoteWithCategory noteWithCat) {
        if (noteWithCat == null) return;
        etTitle.setText(noteWithCat.getNote().getTitle());
        if (!noteWithCat.getNote().isEncrypted()) {
            etContent.setText(noteWithCat.getNote().getContent());
        }
        reminderTime = noteWithCat.getNote().getReminderTime();
        if (noteWithCat.getCategory() != null) {
            for (int i = 1; i < categories.size(); i++) {
                if (categories.get(i).getId() == noteWithCat.getCategory().getId()) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }
    }

    private void showAttachments(List<ImageAttachment> attachments) {
        imageContainer.removeAllViews();
        if (attachments == null || attachments.isEmpty()) {
            imageScroll.setVisibility(View.GONE);
            return;
        }
        imageScroll.setVisibility(View.VISIBLE);
        for (ImageAttachment att : attachments) {
            addImageThumbnail(null, att.getId());
        }
    }

    private void addImageThumbnail(Uri uri, long attachmentId) {
        View thumbView = getLayoutInflater().inflate(R.layout.item_image_attachment, imageContainer, false);
        ImageView iv = thumbView.findViewById(R.id.ivThumb);
        ImageView ivDelete = thumbView.findViewById(R.id.ivDelete);

        if (uri != null) {
            Glide.with(this).load(uri).centerCrop().into(iv);
        }

        ivDelete.setOnClickListener(v -> {
            imageContainer.removeView(thumbView);
            if (attachmentId >= 0) {
                viewModel.markAttachmentDeleted(attachmentId);
                noteRepo.deleteAttachmentById(attachmentId);
            }
            if (imageContainer.getChildCount() == 0) {
                imageScroll.setVisibility(View.GONE);
            }
        });

        imageContainer.addView(thumbView);
        imageScroll.setVisibility(View.VISIBLE);
    }

    private void saveNote() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        int catIndex = spinnerCategory.getSelectedItemPosition();
        Long categoryId = null;
        if (catIndex > 0 && catIndex < categories.size() && categories.get(catIndex) != null) {
            categoryId = categories.get(catIndex).getId();
        }

        viewModel.saveNote(title, content, categoryId, reminderTime);
    }

    @Override
    public void onBackPressed() {
        if (viewModel.isDirty()) {
            new AlertDialog.Builder(this)
                    .setMessage(R.string.discard_changes_msg)
                    .setPositiveButton(R.string.save, (d, w) -> saveNote())
                    .setNegativeButton(R.string.discard, (d, w) -> super.onBackPressed())
                    .setNeutralButton(R.string.cancel, null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.editor_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_save) {
            saveNote();
            return true;
        } else if (item.getItemId() == R.id.action_add_image) {
            imagePicker.launch("image/*");
            return true;
        } else if (item.getItemId() == R.id.action_preview) {
            togglePreview();
            return true;
        } else if (item.getItemId() == R.id.action_encrypt) {
            if (viewModel.isEncryptMode()) {
                viewModel.setEncryptMode(false, null);
                item.setIcon(android.R.drawable.ic_lock_lock);
                Toast.makeText(this, "已取消加密", Toast.LENGTH_SHORT).show();
            } else {
                showEncryptPasswordDialog();
            }
            return true;
        } else if (item.getItemId() == R.id.action_reminder) {
            showDateTimePicker();
            return true;
        } else if (item.getItemId() == R.id.action_delete) {
            if (noteId >= 0) {
                new AlertDialog.Builder(this)
                        .setMessage(R.string.delete_note_confirm)
                        .setPositiveButton(R.string.delete, (d, w) -> {
                            noteRepo.deleteNoteById(noteId);
                            finish();
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
            return true;
        } else if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void togglePreview() {
        isPreviewMode = !isPreviewMode;
        if (isPreviewMode) {
            etContent.setVisibility(View.GONE);
            previewScroll.setVisibility(View.VISIBLE);
            markdownToolbar.setVisibility(View.GONE);
            tvPreview.setText(etContent.getText().toString());
        } else {
            etContent.setVisibility(View.VISIBLE);
            previewScroll.setVisibility(View.GONE);
            markdownToolbar.setVisibility(View.VISIBLE);
        }
    }

    private void showEncryptPasswordDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("输入加密密码");
        new AlertDialog.Builder(this)
                .setTitle("设置加密密码")
                .setView(input)
                .setPositiveButton("确定", (d, w) -> {
                    String pw = input.getText().toString().trim();
                    if (pw.isEmpty()) {
                        Toast.makeText(this, "密码不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    viewModel.setEncryptMode(true, pw);
                    Toast.makeText(this, "加密已启用", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", (d, w) -> {
                    viewModel.setEncryptMode(false, null);
                })
                .show();
    }

    private void showDecryptPasswordDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("输入密码以解密");
        new AlertDialog.Builder(this)
                .setTitle("此笔记已加密")
                .setMessage("请输入密码查看内容")
                .setView(input)
                .setPositiveButton("确定", (d, w) -> {
                    String pw = input.getText().toString().trim();
                    if (pw.isEmpty()) {
                        Toast.makeText(this, "密码不能为空", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    viewModel.tryDecrypt(pw);
                })
                .setNegativeButton("返回", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }

    private void showDateTimePicker() {
        Calendar cal = Calendar.getInstance();
        if (reminderTime > 0) cal.setTimeInMillis(reminderTime);

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_datetime_picker, null);

        Spinner spinnerYear = view.findViewById(R.id.spinnerYear);
        Spinner spinnerMonth = view.findViewById(R.id.spinnerMonth);
        NumberPicker pickerDay = view.findViewById(R.id.pickerDay);
        NumberPicker pickerHour = view.findViewById(R.id.pickerHour);
        NumberPicker pickerMinute = view.findViewById(R.id.pickerMinute);

        // Year: current year ±5
        int thisYear = cal.get(Calendar.YEAR);
        List<String> years = new ArrayList<>();
        for (int y = thisYear - 5; y <= thisYear + 5; y++) years.add(String.valueOf(y));
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);
        spinnerYear.setSelection(5); // current year

        // Month
        String[] months = {"1月","2月","3月","4月","5月","6月","7月","8月","9月","10月","11月","12月"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);
        spinnerMonth.setSelection(cal.get(Calendar.MONTH));

        // Day picker
        pickerDay.setMinValue(1);
        pickerDay.setMaxValue(31);
        pickerDay.setWrapSelectorWheel(false);
        pickerDay.setValue(Math.max(1, Math.min(31, cal.get(Calendar.DAY_OF_MONTH))));

        // Hour picker
        pickerHour.setMinValue(0);
        pickerHour.setMaxValue(23);
        pickerHour.setWrapSelectorWheel(false);
        pickerHour.setValue(Math.max(0, Math.min(23, cal.get(Calendar.HOUR_OF_DAY))));

        // Minute picker
        pickerMinute.setMinValue(0);
        pickerMinute.setMaxValue(59);
        pickerMinute.setWrapSelectorWheel(false);
        pickerMinute.setValue(Math.max(0, Math.min(59, cal.get(Calendar.MINUTE))));

        // Update day max based on year/month selection
        Runnable updateDayMax = () -> {
            int y = Integer.parseInt((String) spinnerYear.getSelectedItem());
            int m = spinnerMonth.getSelectedItemPosition();
            Calendar tmp = Calendar.getInstance();
            tmp.set(y, m, 1);
            pickerDay.setMaxValue(tmp.getActualMaximum(Calendar.DAY_OF_MONTH));
            if (pickerDay.getValue() > pickerDay.getMaxValue()) {
                pickerDay.setValue(pickerDay.getMaxValue());
            }
        };
        spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { updateDayMax.run(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { updateDayMax.run(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        new AlertDialog.Builder(this)
                .setTitle("设置提醒时间")
                .setView(view)
                .setPositiveButton("确定", (d, w) -> {
                    cal.set(Calendar.YEAR, Integer.parseInt((String) spinnerYear.getSelectedItem()));
                    cal.set(Calendar.MONTH, spinnerMonth.getSelectedItemPosition());
                    cal.set(Calendar.DAY_OF_MONTH, pickerDay.getValue());
                    cal.set(Calendar.HOUR_OF_DAY, pickerHour.getValue());
                    cal.set(Calendar.MINUTE, pickerMinute.getValue());
                    cal.set(Calendar.SECOND, 0);
                    reminderTime = cal.getTimeInMillis();

                    if (reminderTime <= System.currentTimeMillis()) {
                        Toast.makeText(this, "提醒时间不能是过去的时间", Toast.LENGTH_SHORT).show();
                        reminderTime = 0;
                        return;
                    }
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());
                    Toast.makeText(this, "已设置：" + sdf.format(new Date(reminderTime)), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .setNeutralButton("清除提醒", (d, w) -> {
                    reminderTime = 0;
                    Toast.makeText(this, "提醒已清除", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
