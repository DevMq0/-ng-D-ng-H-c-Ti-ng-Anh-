package com.example.apphoctienganh.admin;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SentenceArrangementManagementActivity extends AppCompatActivity {

    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";
    private LinearLayout questionListLayout;
    private EditText edtCorrectSentence, edtShuffledWords, edtHint;
    private TextView tvStatus, tvPreview;
    private int editingQuestionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("🔤 Quản lý Sắp xếp câu");

        // Kiểm tra quyền admin
        AdminAuthManager authManager = AdminAuthManager.getInstance(this);
        if (!authManager.isAdminLoggedIn()) {
            Toast.makeText(this, "❌ Cần đăng nhập Admin!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initDatabase();
        createLayout();
        loadQuestionList();
    }

    private void initDatabase() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            // Tạo bảng sắp xếp câu nếu chưa tồn tại
            database.execSQL("CREATE TABLE IF NOT EXISTS SapXepCau (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "correct_sentence TEXT NOT NULL, " +
                    "shuffled_words TEXT NOT NULL, " +
                    "hint TEXT, " +
                    "difficulty_level INTEGER DEFAULT 1, " +
                    "category TEXT DEFAULT 'General', " +
                    "word_count INTEGER DEFAULT 0, " +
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
        headerText.setText("🔤 QUẢN LÝ SẮP XẾP CÂU");
        headerText.setTextSize(20);
        headerText.setTextColor(0xFF1976D2);
        headerText.setTypeface(null, android.graphics.Typeface.BOLD);
        headerText.setGravity(android.view.Gravity.CENTER);
        headerText.setPadding(0, 0, 0, 20);
        mainLayout.addView(headerText);

        // Instructions
        TextView instructionText = new TextView(this);
        instructionText.setText("💡 Hướng dẫn: Nhập câu đúng, hệ thống sẽ tự động tạo từ xáo trộn. Bạn cũng có thể tự nhập từ xáo trộn.");
        instructionText.setTextSize(12);
        instructionText.setTextColor(0xFF666666);
        instructionText.setPadding(8, 8, 8, 8);
        instructionText.setBackgroundColor(0xFFFFF3E0);
        LinearLayout.LayoutParams instructionParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        instructionParams.setMargins(0, 0, 0, 16);
        instructionText.setLayoutParams(instructionParams);
        mainLayout.addView(instructionText);

        // Form thêm/sửa câu sắp xếp
        createSentenceForm(mainLayout);

        // Danh sách câu sắp xếp
        createSentenceListSection(mainLayout);

        scrollView.addView(mainLayout);
        setContentView(scrollView);
    }

    private void createSentenceForm(LinearLayout parent) {
        CardView formCard = createCard();
        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(16, 16, 16, 16);

        TextView formTitle = new TextView(this);
        formTitle.setText("➕ Thêm/Sửa Câu sắp xếp");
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

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 4, 0, 12);

        // Correct Sentence
        TextView lblCorrectSentence = new TextView(this);
        lblCorrectSentence.setText("✅ Câu đúng (đáp án):");
        lblCorrectSentence.setTextColor(0xFF333333);
        lblCorrectSentence.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblCorrectSentence);

        edtCorrectSentence = new EditText(this);
        edtCorrectSentence.setHint("Ví dụ: I am learning English every day");
        edtCorrectSentence.setPadding(12, 12, 12, 12);
        edtCorrectSentence.setBackgroundColor(0xFFE8F5E8);
        edtCorrectSentence.setMinLines(2);
        edtCorrectSentence.setLayoutParams(params);
        formLayout.addView(edtCorrectSentence);

        // Auto-shuffle button
        Button btnAutoShuffle = createButton("🎲 Tạo từ xáo trộn tự động", 0xFF9C27B0);
        btnAutoShuffle.setOnClickListener(v -> autoShuffleWords());
        formLayout.addView(btnAutoShuffle);

        // Shuffled Words
        TextView lblShuffledWords = new TextView(this);
        lblShuffledWords.setText("🔀 Từ xáo trộn (cách nhau bởi dấu phẩy):");
        lblShuffledWords.setTextColor(0xFF333333);
        lblShuffledWords.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblShuffledWords);

        edtShuffledWords = new EditText(this);
        edtShuffledWords.setHint("Ví dụ: day, every, learning, am, English, I");
        edtShuffledWords.setPadding(12, 12, 12, 12);
        edtShuffledWords.setBackgroundColor(0xFFFFF8E1);
        edtShuffledWords.setMinLines(2);
        edtShuffledWords.setLayoutParams(params);
        formLayout.addView(edtShuffledWords);

        // Preview
        TextView lblPreview = new TextView(this);
        lblPreview.setText("👁️ Xem trước:");
        lblPreview.setTextColor(0xFF333333);
        lblPreview.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblPreview);

        tvPreview = new TextView(this);
        tvPreview.setText("Nhập câu đúng và nhấn 'Tạo từ xáo trộn' để xem trước");
        tvPreview.setTextSize(12);
        tvPreview.setTextColor(0xFF666666);
        tvPreview.setPadding(12, 12, 12, 12);
        tvPreview.setBackgroundColor(0xFFF0F0F0);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        previewParams.setMargins(0, 4, 0, 12);
        tvPreview.setLayoutParams(previewParams);
        formLayout.addView(tvPreview);

        // Hint
        TextView lblHint = new TextView(this);
        lblHint.setText("💡 Gợi ý (tùy chọn):");
        lblHint.setTextColor(0xFF333333);
        lblHint.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblHint);

        edtHint = new EditText(this);
        edtHint.setHint("Ví dụ: Câu diễn tả thói quen hàng ngày");
        edtHint.setPadding(12, 12, 12, 12);
        edtHint.setBackgroundColor(0xFFE1F5FE);
        edtHint.setLayoutParams(params);
        formLayout.addView(edtHint);

        // Buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        Button btnSave = createButton("💾 Lưu", 0xFF4CAF50);
        btnSave.setOnClickListener(v -> saveSentenceExercise());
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

    private void createSentenceListSection(LinearLayout parent) {
        CardView listCard = createCard();
        LinearLayout listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(16, 16, 16, 16);

        TextView listTitle = new TextView(this);
        listTitle.setText("📋 Danh sách Câu sắp xếp");
        listTitle.setTextSize(16);
        listTitle.setTextColor(0xFF1976D2);
        listTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        listTitle.setPadding(0, 0, 0, 12);
        listLayout.addView(listTitle);

        questionListLayout = new LinearLayout(this);
        questionListLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.addView(questionListLayout);

        Button btnRefresh = createButton("🔄 Làm mới danh sách", 0xFF2196F3);
        btnRefresh.setOnClickListener(v -> loadQuestionList());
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

    private void autoShuffleWords() {
        String correctSentence = edtCorrectSentence.getText().toString().trim();
        if (TextUtils.isEmpty(correctSentence)) {
            Toast.makeText(this, "❌ Vui lòng nhập câu đúng trước!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Tách từ và xáo trộn
            String[] words = correctSentence.split("\\s+");
            List<String> wordList = new ArrayList<>(Arrays.asList(words));
            Collections.shuffle(wordList);

            // Tạo chuỗi từ xáo trộn
            String shuffledWords = String.join(", ", wordList);
            edtShuffledWords.setText(shuffledWords);

            // Cập nhật preview
            updatePreview(correctSentence, shuffledWords);

            Toast.makeText(this, "✅ Đã tạo từ xáo trộn tự động!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi tạo từ xáo trộn: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updatePreview(String correctSentence, String shuffledWords) {
        String preview = "✅ Câu đúng: " + correctSentence + "\n\n" +
                        "🔀 Từ xáo trộn: " + shuffledWords.replace(",", " |");
        tvPreview.setText(preview);
    }

    private void loadQuestionList() {
        try {
            questionListLayout.removeAllViews();

            Cursor cursor = database.rawQuery(
                "SELECT id, correct_sentence, shuffled_words, hint FROM SapXepCau ORDER BY created_date DESC",
                null
            );

            if (cursor.getCount() == 0) {
                TextView emptyText = new TextView(this);
                emptyText.setText("📭 Chưa có câu sắp xếp nào. Hãy thêm câu sắp xếp mới!");
                emptyText.setTextColor(0xFF757575);
                emptyText.setGravity(android.view.Gravity.CENTER);
                emptyText.setPadding(16, 32, 16, 32);
                questionListLayout.addView(emptyText);
            } else {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(0);
                    String correctSentence = cursor.getString(1);
                    String shuffledWords = cursor.getString(2);
                    String hint = cursor.getString(3);

                    createSentenceItem(id, correctSentence, shuffledWords, hint);
                }
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách câu sắp xếp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createSentenceItem(int id, String correctSentence, String shuffledWords, String hint) {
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

        // Correct sentence
        TextView correctText = new TextView(this);
        correctText.setText("✅ Câu đúng: " + correctSentence);
        correctText.setTextSize(14);
        correctText.setTextColor(0xFF333333);
        correctText.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(correctText);

        // Shuffled words
        TextView shuffledText = new TextView(this);
        shuffledText.setText("🔀 Từ xáo trộn: " + shuffledWords.replace(",", " |"));
        shuffledText.setTextSize(12);
        shuffledText.setTextColor(0xFF666666);
        shuffledText.setPadding(0, 8, 0, 4);
        itemLayout.addView(shuffledText);

        // Hint
        if (!TextUtils.isEmpty(hint)) {
            TextView hintText = new TextView(this);
            hintText.setText("💡 Gợi ý: " + hint);
            hintText.setTextSize(12);
            hintText.setTextColor(0xFF2196F3);
            hintText.setPadding(0, 0, 0, 8);
            itemLayout.addView(hintText);
        }

        // Action buttons
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = createSmallButton("✏️ Sửa", 0xFF2196F3);
        btnEdit.setOnClickListener(v -> editSentenceExercise(id, correctSentence, shuffledWords, hint));
        actionLayout.addView(btnEdit);

        Button btnDelete = createSmallButton("🗑️ Xóa", 0xFFE53935);
        btnDelete.setOnClickListener(v -> confirmDeleteSentenceExercise(id, correctSentence));
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        deleteParams.setMargins(8, 0, 0, 0);
        btnDelete.setLayoutParams(deleteParams);
        actionLayout.addView(btnDelete);

        itemLayout.addView(actionLayout);
        itemCard.addView(itemLayout);
        questionListLayout.addView(itemCard);
    }

    private void saveSentenceExercise() {
        String correctSentence = edtCorrectSentence.getText().toString().trim();
        String shuffledWords = edtShuffledWords.getText().toString().trim();
        String hint = edtHint.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(correctSentence) || TextUtils.isEmpty(shuffledWords)) {
            Toast.makeText(this, "❌ Vui lòng nhập câu đúng và từ xáo trộn!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            ContentValues values = new ContentValues();
            values.put("correct_sentence", correctSentence);
            values.put("shuffled_words", shuffledWords);
            values.put("hint", hint.isEmpty() ? null : hint);
            values.put("word_count", correctSentence.split("\\s+").length);

            if (editingQuestionId == -1) {
                // Thêm mới
                long result = database.insert("SapXepCau", null, values);
                if (result != -1) {
                    Toast.makeText(this, "✅ Đã thêm câu sắp xếp thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi thêm câu sắp xếp!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Cập nhật
                int result = database.update("SapXepCau", values, "id = ?", new String[]{String.valueOf(editingQuestionId)});
                if (result > 0) {
                    Toast.makeText(this, "✅ Đã cập nhật câu sắp xếp thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi cập nhật câu sắp xếp!", Toast.LENGTH_SHORT).show();
                }
            }

            clearForm();
            loadQuestionList();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi lưu câu sắp xếp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void editSentenceExercise(int id, String correctSentence, String shuffledWords, String hint) {
        editingQuestionId = id;
        edtCorrectSentence.setText(correctSentence);
        edtShuffledWords.setText(shuffledWords);
        edtHint.setText(hint != null ? hint : "");

        tvStatus.setText("✏️ Chế độ: Đang sửa câu \"" + correctSentence + "\"");
        tvStatus.setTextColor(0xFFFF9800);

        // Cập nhật preview
        updatePreview(correctSentence, shuffledWords);

        Toast.makeText(this, "📝 Đang sửa câu sắp xếp #" + id, Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteSentenceExercise(int id, String correctSentence) {
        new AlertDialog.Builder(this)
            .setTitle("🗑️ Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa câu sắp xếp này?\n\n\"" + correctSentence + "\"\n\nThao tác này không thể hoàn tác!")
            .setPositiveButton("Xóa", (dialog, which) -> deleteSentenceExercise(id, correctSentence))
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void deleteSentenceExercise(int id, String correctSentence) {
        try {
            int result = database.delete("SapXepCau", "id = ?", new String[]{String.valueOf(id)});
            if (result > 0) {
                Toast.makeText(this, "✅ Đã xóa câu sắp xếp thành công!", Toast.LENGTH_SHORT).show();
                loadQuestionList();
            } else {
                Toast.makeText(this, "❌ Lỗi xóa câu sắp xếp!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi xóa câu sắp xếp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editingQuestionId = -1;
        edtCorrectSentence.setText("");
        edtShuffledWords.setText("");
        edtHint.setText("");
        tvStatus.setText("📝 Chế độ: Thêm mới");
        tvStatus.setTextColor(0xFF4CAF50);
        tvPreview.setText("Nhập câu đúng và nhấn 'Tạo từ xáo trộn' để xem trước");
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
