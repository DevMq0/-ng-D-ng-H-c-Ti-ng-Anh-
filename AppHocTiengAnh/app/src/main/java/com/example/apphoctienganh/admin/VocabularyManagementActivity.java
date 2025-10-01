package com.example.apphoctienganh.admin;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.apphoctienganh.database.Database;

import java.util.ArrayList;
import java.util.List;

public class VocabularyManagementActivity extends AppCompatActivity {

    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";
    private LinearLayout vocabularyListLayout;
    private EditText edtEnglishWord, edtVietnameseWord, edtExampleSentence;
    private TextView tvStatus;
    private int editingVocabId = -1; // -1 means adding new, otherwise editing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("📖 Quản lý Từ vựng");

        // Kiểm tra quyền admin
        AdminAuthManager authManager = AdminAuthManager.getInstance(this);
        if (!authManager.isAdminLoggedIn()) {
            Toast.makeText(this, "❌ Cần đăng nhập Admin!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initDatabase();
        createLayout();
        loadVocabularyList();
    }

    private void initDatabase() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            // Tạo bảng từ vựng nếu chưa tồn tại
            database.execSQL("CREATE TABLE IF NOT EXISTS TuVung (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "english_word TEXT NOT NULL, " +
                    "vietnamese_word TEXT NOT NULL, " +
                    "example_sentence TEXT, " +
                    "category TEXT DEFAULT 'General', " +
                    "difficulty_level INTEGER DEFAULT 1, " +
                    "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khởi tạo database: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createLayout() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(16, 16, 16, 16);
        mainLayout.setBackgroundColor(0xFFF5F5F5);

        // Header
        TextView headerText = new TextView(this);
        headerText.setText("📖 QUẢN LÝ TỪ VỰNG");
        headerText.setTextSize(20);
        headerText.setTextColor(0xFF1976D2);
        headerText.setTypeface(null, android.graphics.Typeface.BOLD);
        headerText.setGravity(android.view.Gravity.CENTER);
        headerText.setPadding(0, 0, 0, 20);
        mainLayout.addView(headerText);

        // Form thêm/sửa từ vựng
        createVocabularyForm(mainLayout);

        // Danh sách từ vựng
        createVocabularyListSection(mainLayout);

        scrollView.addView(mainLayout);
        setContentView(scrollView);
    }

    private void createVocabularyForm(LinearLayout parent) {
        CardView formCard = createCard();
        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(16, 16, 16, 16);

        TextView formTitle = new TextView(this);
        formTitle.setText("➕ Thêm/Sửa Từ vựng");
        formTitle.setTextSize(16);
        formTitle.setTextColor(0xFF1976D2);
        formTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        formTitle.setPadding(0, 0, 0, 12);
        formLayout.addView(formTitle);

        // Trạng thái
        tvStatus = new TextView(this);
        tvStatus.setText("📝 Chế độ: Thêm mới");
        tvStatus.setTextSize(12);
        tvStatus.setTextColor(0xFF4CAF50);
        tvStatus.setPadding(0, 0, 0, 8);
        formLayout.addView(tvStatus);

        // English word
        TextView lblEnglish = new TextView(this);
        lblEnglish.setText("🇺🇸 Từ tiếng Anh:");
        lblEnglish.setTextColor(0xFF333333);
        lblEnglish.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblEnglish);

        edtEnglishWord = new EditText(this);
        edtEnglishWord.setHint("Nhập từ tiếng Anh");
        edtEnglishWord.setPadding(12, 12, 12, 12);
        edtEnglishWord.setBackgroundColor(0xFFF8F8F8);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 4, 0, 12);
        edtEnglishWord.setLayoutParams(params);
        formLayout.addView(edtEnglishWord);

        // Vietnamese word
        TextView lblVietnamese = new TextView(this);
        lblVietnamese.setText("🇻🇳 Nghĩa tiếng Việt:");
        lblVietnamese.setTextColor(0xFF333333);
        lblVietnamese.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblVietnamese);

        edtVietnameseWord = new EditText(this);
        edtVietnameseWord.setHint("Nhập nghĩa tiếng Việt");
        edtVietnameseWord.setPadding(12, 12, 12, 12);
        edtVietnameseWord.setBackgroundColor(0xFFF8F8F8);
        edtVietnameseWord.setLayoutParams(params);
        formLayout.addView(edtVietnameseWord);

        // Example sentence
        TextView lblExample = new TextView(this);
        lblExample.setText("📝 Câu ví dụ:");
        lblExample.setTextColor(0xFF333333);
        lblExample.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblExample);

        edtExampleSentence = new EditText(this);
        edtExampleSentence.setHint("Nhập câu ví dụ (tùy chọn)");
        edtExampleSentence.setPadding(12, 12, 12, 12);
        edtExampleSentence.setBackgroundColor(0xFFF8F8F8);
        edtExampleSentence.setLayoutParams(params);
        formLayout.addView(edtExampleSentence);

        // Buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        Button btnSave = createButton("💾 Lưu", 0xFF4CAF50);
        btnSave.setOnClickListener(v -> saveVocabulary());
        buttonLayout.addView(btnSave);

        Button btnClear = createButton("🔄 Làm mới", 0xFF757575);
        btnClear.setOnClickListener(v -> clearForm());
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        clearParams.setMargins(8, 0, 0, 0);
        btnClear.setLayoutParams(clearParams);
        buttonLayout.addView(btnClear);

        formLayout.addView(buttonLayout);
        formCard.addView(formLayout);
        parent.addView(formCard);
    }

    private void createVocabularyListSection(LinearLayout parent) {
        CardView listCard = createCard();
        LinearLayout listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(16, 16, 16, 16);

        TextView listTitle = new TextView(this);
        listTitle.setText("📋 Danh sách Từ vựng");
        listTitle.setTextSize(16);
        listTitle.setTextColor(0xFF1976D2);
        listTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        listTitle.setPadding(0, 0, 0, 12);
        listLayout.addView(listTitle);

        vocabularyListLayout = new LinearLayout(this);
        vocabularyListLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.addView(vocabularyListLayout);

        Button btnRefresh = createButton("🔄 Làm mới danh sách", 0xFF2196F3);
        btnRefresh.setOnClickListener(v -> loadVocabularyList());
        listLayout.addView(btnRefresh);

        // Nút quay lại Admin
        Button btnBackToAdmin = createButton("🏠 Quay lại Admin", 0xFF616161);
        btnBackToAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminActivity.class);
            startActivity(intent);
            finish();
        });
        listLayout.addView(btnBackToAdmin);

        listCard.addView(listLayout);
        parent.addView(listCard);
    }

    private void loadVocabularyList() {
        try {
            vocabularyListLayout.removeAllViews();

            Cursor cursor = database.rawQuery(
                "SELECT id, english_word, vietnamese_word, example_sentence FROM TuVung ORDER BY created_date DESC",
                null
            );

            if (cursor.getCount() == 0) {
                TextView emptyText = new TextView(this);
                emptyText.setText("📭 Chưa có từ vựng nào. Hãy thêm từ vựng mới!");
                emptyText.setTextColor(0xFF757575);
                emptyText.setGravity(android.view.Gravity.CENTER);
                emptyText.setPadding(16, 32, 16, 32);
                vocabularyListLayout.addView(emptyText);
            } else {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(0);
                    String englishWord = cursor.getString(1);
                    String vietnameseWord = cursor.getString(2);
                    String exampleSentence = cursor.getString(3);

                    createVocabularyItem(id, englishWord, vietnameseWord, exampleSentence);
                }
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách từ vựng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createVocabularyItem(int id, String englishWord, String vietnameseWord, String exampleSentence) {
        CardView itemCard = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 8);
        itemCard.setLayoutParams(cardParams);
        itemCard.setCardElevation(2);
        itemCard.setRadius(8);
        itemCard.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);
        itemLayout.setPadding(12, 12, 12, 12);

        // Word info
        TextView wordInfo = new TextView(this);
        wordInfo.setText("🇺🇸 " + englishWord + " → 🇻🇳 " + vietnameseWord);
        wordInfo.setTextSize(14);
        wordInfo.setTextColor(0xFF333333);
        wordInfo.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(wordInfo);

        if (!TextUtils.isEmpty(exampleSentence)) {
            TextView exampleInfo = new TextView(this);
            exampleInfo.setText("📝 " + exampleSentence);
            exampleInfo.setTextSize(12);
            exampleInfo.setTextColor(0xFF666666);
            exampleInfo.setPadding(0, 4, 0, 8);
            itemLayout.addView(exampleInfo);
        }

        // Action buttons
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = createSmallButton("✏️ Sửa", 0xFF2196F3);
        btnEdit.setOnClickListener(v -> editVocabulary(id, englishWord, vietnameseWord, exampleSentence));
        actionLayout.addView(btnEdit);

        Button btnDelete = createSmallButton("🗑️ Xóa", 0xFFE53935);
        btnDelete.setOnClickListener(v -> confirmDeleteVocabulary(id, englishWord));
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        deleteParams.setMargins(8, 0, 0, 0);
        btnDelete.setLayoutParams(deleteParams);
        actionLayout.addView(btnDelete);

        itemLayout.addView(actionLayout);
        itemCard.addView(itemLayout);
        vocabularyListLayout.addView(itemCard);
    }

    private void saveVocabulary() {
        String englishWord = edtEnglishWord.getText().toString().trim();
        String vietnameseWord = edtVietnameseWord.getText().toString().trim();
        String exampleSentence = edtExampleSentence.getText().toString().trim();

        if (TextUtils.isEmpty(englishWord) || TextUtils.isEmpty(vietnameseWord)) {
            Toast.makeText(this, "❌ Vui lòng nhập từ tiếng Anh và nghĩa tiếng Việt!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            ContentValues values = new ContentValues();
            values.put("english_word", englishWord);
            values.put("vietnamese_word", vietnameseWord);
            values.put("example_sentence", exampleSentence.isEmpty() ? null : exampleSentence);

            if (editingVocabId == -1) {
                // Thêm mới
                long result = database.insert("TuVung", null, values);
                if (result != -1) {
                    Toast.makeText(this, "✅ Đã thêm từ vựng thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi thêm từ vựng!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Cập nhật
                int result = database.update("TuVung", values, "id = ?", new String[]{String.valueOf(editingVocabId)});
                if (result > 0) {
                    Toast.makeText(this, "✅ Đã cập nhật từ vựng thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi cập nhật từ vựng!", Toast.LENGTH_SHORT).show();
                }
            }

            clearForm();
            loadVocabularyList();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi lưu từ vựng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void editVocabulary(int id, String englishWord, String vietnameseWord, String exampleSentence) {
        editingVocabId = id;
        edtEnglishWord.setText(englishWord);
        edtVietnameseWord.setText(vietnameseWord);
        edtExampleSentence.setText(exampleSentence != null ? exampleSentence : "");

        tvStatus.setText("✏️ Chế độ: Đang sửa từ \"" + englishWord + "\"");
        tvStatus.setTextColor(0xFFFF9800);

        Toast.makeText(this, "📝 Đang sửa từ vựng: " + englishWord, Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteVocabulary(int id, String englishWord) {
        new AlertDialog.Builder(this)
            .setTitle("🗑️ Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa từ vựng \"" + englishWord + "\"?")
            .setPositiveButton("Xóa", (dialog, which) -> deleteVocabulary(id, englishWord))
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void deleteVocabulary(int id, String englishWord) {
        try {
            int result = database.delete("TuVung", "id = ?", new String[]{String.valueOf(id)});
            if (result > 0) {
                Toast.makeText(this, "✅ Đã xóa từ vựng \"" + englishWord + "\"", Toast.LENGTH_SHORT).show();
                loadVocabularyList();
            } else {
                Toast.makeText(this, "❌ Lỗi xóa từ vựng!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi xóa từ vựng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editingVocabId = -1;
        edtEnglishWord.setText("");
        edtVietnameseWord.setText("");
        edtExampleSentence.setText("");
        tvStatus.setText("📝 Chế độ: Thêm mới");
        tvStatus.setTextColor(0xFF4CAF50);
    }

    private CardView createCard() {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);
        card.setCardElevation(4);
        card.setRadius(8);
        card.setCardBackgroundColor(0xFFFFFFFF);
        return card;
    }

    private Button createButton(String text, int backgroundColor) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(backgroundColor);
        button.setPadding(16, 12, 16, 12);
        button.setAllCaps(false);
        return button;
    }

    private Button createSmallButton(String text, int backgroundColor) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(12);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(backgroundColor);
        button.setPadding(12, 8, 12, 8);
        button.setAllCaps(false);
        return button;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
