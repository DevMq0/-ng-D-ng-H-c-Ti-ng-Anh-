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

public class FillBlanksManagementActivity extends AppCompatActivity {

    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";
    private LinearLayout questionListLayout;
    private EditText edtSentence, edtBlankWord, edtHint;
    private TextView tvStatus;
    private int editingQuestionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("📄 Quản lý Điền khuyết");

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
            // Tạo bảng câu hỏi điền khuyết nếu chưa tồn tại
            database.execSQL("CREATE TABLE IF NOT EXISTS DienKhuyet (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "sentence TEXT NOT NULL, " +
                    "blank_word TEXT NOT NULL, " +
                    "hint TEXT, " +
                    "difficulty_level INTEGER DEFAULT 1, " +
                    "category TEXT DEFAULT 'General', " +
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
        headerText.setText("📄 QUẢN LÝ ĐIỀN KHUYẾT");
        headerText.setTextSize(20);
        headerText.setTextColor(0xFF1976D2);
        headerText.setTypeface(null, android.graphics.Typeface.BOLD);
        headerText.setGravity(android.view.Gravity.CENTER);
        headerText.setPadding(0, 0, 0, 20);
        mainLayout.addView(headerText);

        // Instructions
        TextView instructionText = new TextView(this);
        instructionText.setText("💡 Hướng dẫn: Trong câu, hãy dùng dấu gạch dưới (_____) để đánh dấu chỗ trống cần điền");
        instructionText.setTextSize(12);
        instructionText.setTextColor(0xFF666666);
        instructionText.setPadding(8, 8, 8, 8);
        instructionText.setBackgroundColor(0xFFFFF9C4);
        LinearLayout.LayoutParams instructionParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        instructionParams.setMargins(0, 0, 0, 16);
        instructionText.setLayoutParams(instructionParams);
        mainLayout.addView(instructionText);

        // Form thêm/sửa câu hỏi
        createQuestionForm(mainLayout);

        // Danh sách câu hỏi
        createQuestionListSection(mainLayout);

        scrollView.addView(mainLayout);
        setContentView(scrollView);
    }

    private void createQuestionForm(LinearLayout parent) {
        CardView formCard = createCard();
        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(16, 16, 16, 16);

        TextView formTitle = new TextView(this);
        formTitle.setText("➕ Thêm/Sửa Câu điền khuyết");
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

        // Sentence with blanks
        TextView lblSentence = new TextView(this);
        lblSentence.setText("📝 Câu có chỗ trống (dùng _____ để đánh dấu chỗ trống):");
        lblSentence.setTextColor(0xFF333333);
        lblSentence.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblSentence);

        edtSentence = new EditText(this);
        edtSentence.setHint("Ví dụ: I _____ to school every day.");
        edtSentence.setPadding(12, 12, 12, 12);
        edtSentence.setBackgroundColor(0xFFF8F8F8);
        edtSentence.setMinLines(2);
        edtSentence.setLayoutParams(params);
        formLayout.addView(edtSentence);

        // Blank word (correct answer)
        TextView lblBlankWord = new TextView(this);
        lblBlankWord.setText("✅ Từ điền vào chỗ trống (đáp án đúng):");
        lblBlankWord.setTextColor(0xFF333333);
        lblBlankWord.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblBlankWord);

        edtBlankWord = new EditText(this);
        edtBlankWord.setHint("Ví dụ: go");
        edtBlankWord.setPadding(12, 12, 12, 12);
        edtBlankWord.setBackgroundColor(0xFFE8F5E8);
        edtBlankWord.setLayoutParams(params);
        formLayout.addView(edtBlankWord);

        // Hint
        TextView lblHint = new TextView(this);
        lblHint.setText("💡 Gợi ý (tùy chọn):");
        lblHint.setTextColor(0xFF333333);
        lblHint.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblHint);

        edtHint = new EditText(this);
        edtHint.setHint("Ví dụ: động từ chỉ hành động di chuyển");
        edtHint.setPadding(12, 12, 12, 12);
        edtHint.setBackgroundColor(0xFFFFF8E1);
        edtHint.setLayoutParams(params);
        formLayout.addView(edtHint);

        // Buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        Button btnSave = createButton("💾 Lưu", 0xFF4CAF50);
        btnSave.setOnClickListener(v -> saveQuestion());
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

    private void createQuestionListSection(LinearLayout parent) {
        CardView listCard = createCard();
        LinearLayout listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(16, 16, 16, 16);

        TextView listTitle = new TextView(this);
        listTitle.setText("📋 Danh sách Câu điền khuyết");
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

    private void loadQuestionList() {
        try {
            questionListLayout.removeAllViews();

            Cursor cursor = database.rawQuery(
                "SELECT id, sentence, blank_word, hint FROM DienKhuyet ORDER BY created_date DESC",
                null
            );

            if (cursor.getCount() == 0) {
                TextView emptyText = new TextView(this);
                emptyText.setText("📭 Chưa có câu hỏi điền khuyết nào. Hãy thêm câu hỏi mới!");
                emptyText.setTextColor(0xFF757575);
                emptyText.setGravity(android.view.Gravity.CENTER);
                emptyText.setPadding(16, 32, 16, 32);
                questionListLayout.addView(emptyText);
            } else {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(0);
                    String sentence = cursor.getString(1);
                    String blankWord = cursor.getString(2);
                    String hint = cursor.getString(3);

                    createQuestionItem(id, sentence, blankWord, hint);
                }
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách câu hỏi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createQuestionItem(int id, String sentence, String blankWord, String hint) {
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

        // Sentence
        TextView sentenceText = new TextView(this);
        sentenceText.setText("📝 " + sentence);
        sentenceText.setTextSize(14);
        sentenceText.setTextColor(0xFF333333);
        sentenceText.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(sentenceText);

        // Answer
        TextView answerText = new TextView(this);
        answerText.setText("✅ Đáp án: " + blankWord);
        answerText.setTextSize(12);
        answerText.setTextColor(0xFF4CAF50);
        answerText.setTypeface(null, android.graphics.Typeface.BOLD);
        answerText.setPadding(0, 8, 0, 4);
        itemLayout.addView(answerText);

        // Hint
        if (!TextUtils.isEmpty(hint)) {
            TextView hintText = new TextView(this);
            hintText.setText("💡 Gợi ý: " + hint);
            hintText.setTextSize(12);
            hintText.setTextColor(0xFF666666);
            hintText.setPadding(0, 0, 0, 8);
            itemLayout.addView(hintText);
        }

        // Action buttons
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = createSmallButton("✏️ Sửa", 0xFF2196F3);
        btnEdit.setOnClickListener(v -> editQuestion(id, sentence, blankWord, hint));
        actionLayout.addView(btnEdit);

        Button btnDelete = createSmallButton("🗑️ Xóa", 0xFFE53935);
        btnDelete.setOnClickListener(v -> confirmDeleteQuestion(id, sentence));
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

    private void saveQuestion() {
        String sentence = edtSentence.getText().toString().trim();
        String blankWord = edtBlankWord.getText().toString().trim();
        String hint = edtHint.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(sentence) || TextUtils.isEmpty(blankWord)) {
            Toast.makeText(this, "❌ Vui lòng nhập câu và từ điền vào chỗ trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!sentence.contains("_____")) {
            Toast.makeText(this, "❌ Câu phải chứa dấu gạch dưới (_____) để đánh dấu chỗ trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            ContentValues values = new ContentValues();
            values.put("sentence", sentence);
            values.put("blank_word", blankWord);
            values.put("hint", hint.isEmpty() ? null : hint);

            if (editingQuestionId == -1) {
                // Thêm mới
                long result = database.insert("DienKhuyet", null, values);
                if (result != -1) {
                    Toast.makeText(this, "✅ Đã thêm câu hỏi thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi thêm câu hỏi!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Cập nhật
                int result = database.update("DienKhuyet", values, "id = ?", new String[]{String.valueOf(editingQuestionId)});
                if (result > 0) {
                    Toast.makeText(this, "✅ Đã cập nhật câu hỏi thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi cập nhật câu hỏi!", Toast.LENGTH_SHORT).show();
                }
            }

            clearForm();
            loadQuestionList();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi lưu câu hỏi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void editQuestion(int id, String sentence, String blankWord, String hint) {
        editingQuestionId = id;
        edtSentence.setText(sentence);
        edtBlankWord.setText(blankWord);
        edtHint.setText(hint != null ? hint : "");

        tvStatus.setText("✏️ Chế độ: Đang sửa câu hỏi #" + id);
        tvStatus.setTextColor(0xFFFF9800);

        Toast.makeText(this, "📝 Đang sửa câu hỏi #" + id, Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteQuestion(int id, String sentence) {
        new AlertDialog.Builder(this)
            .setTitle("🗑️ Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa câu hỏi này?\n\n\"" + sentence + "\"\n\nThao tác này không thể hoàn tác!")
            .setPositiveButton("Xóa", (dialog, which) -> deleteQuestion(id))
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void deleteQuestion(int id) {
        try {
            int result = database.delete("DienKhuyet", "id = ?", new String[]{String.valueOf(id)});
            if (result > 0) {
                Toast.makeText(this, "✅ Đã xóa câu hỏi thành công!", Toast.LENGTH_SHORT).show();
                loadQuestionList();
            } else {
                Toast.makeText(this, "❌ Lỗi xóa câu hỏi!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi xóa câu hỏi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editingQuestionId = -1;
        edtSentence.setText("");
        edtBlankWord.setText("");
        edtHint.setText("");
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
