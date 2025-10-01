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

public class MultipleChoiceManagementActivity extends AppCompatActivity {

    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";
    private LinearLayout questionListLayout;
    private EditText edtQuestion, edtOptionA, edtOptionB, edtOptionC, edtOptionD, edtCorrectAnswer;
    private TextView tvStatus;
    private int editingQuestionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("📝 Quản lý Trắc nghiệm");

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
            // Tạo bảng câu hỏi trắc nghiệm nếu chưa tồn tại
            database.execSQL("CREATE TABLE IF NOT EXISTS TracNghiem (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "question TEXT NOT NULL, " +
                    "option_a TEXT NOT NULL, " +
                    "option_b TEXT NOT NULL, " +
                    "option_c TEXT NOT NULL, " +
                    "option_d TEXT NOT NULL, " +
                    "correct_answer TEXT NOT NULL, " +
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
        headerText.setText("📝 QUẢN LÝ TRẮC NGHIỆM");
        headerText.setTextSize(20);
        headerText.setTextColor(0xFF1976D2);
        headerText.setTypeface(null, android.graphics.Typeface.BOLD);
        headerText.setGravity(android.view.Gravity.CENTER);
        headerText.setPadding(0, 0, 0, 20);
        mainLayout.addView(headerText);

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
        formTitle.setText("➕ Thêm/Sửa Câu hỏi");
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

        // Question
        TextView lblQuestion = new TextView(this);
        lblQuestion.setText("❓ Câu hỏi:");
        lblQuestion.setTextColor(0xFF333333);
        lblQuestion.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblQuestion);

        edtQuestion = new EditText(this);
        edtQuestion.setHint("Nhập câu hỏi");
        edtQuestion.setPadding(12, 12, 12, 12);
        edtQuestion.setBackgroundColor(0xFFF8F8F8);
        edtQuestion.setMinLines(2);
        edtQuestion.setLayoutParams(params);
        formLayout.addView(edtQuestion);

        // Option A
        TextView lblOptionA = new TextView(this);
        lblOptionA.setText("🅰️ Đáp án A:");
        lblOptionA.setTextColor(0xFF333333);
        lblOptionA.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblOptionA);

        edtOptionA = new EditText(this);
        edtOptionA.setHint("Nhập đáp án A");
        edtOptionA.setPadding(12, 12, 12, 12);
        edtOptionA.setBackgroundColor(0xFFF8F8F8);
        edtOptionA.setLayoutParams(params);
        formLayout.addView(edtOptionA);

        // Option B
        TextView lblOptionB = new TextView(this);
        lblOptionB.setText("🅱️ Đáp án B:");
        lblOptionB.setTextColor(0xFF333333);
        lblOptionB.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblOptionB);

        edtOptionB = new EditText(this);
        edtOptionB.setHint("Nhập đáp án B");
        edtOptionB.setPadding(12, 12, 12, 12);
        edtOptionB.setBackgroundColor(0xFFF8F8F8);
        edtOptionB.setLayoutParams(params);
        formLayout.addView(edtOptionB);

        // Option C
        TextView lblOptionC = new TextView(this);
        lblOptionC.setText("🅲 Đáp án C:");
        lblOptionC.setTextColor(0xFF333333);
        lblOptionC.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblOptionC);

        edtOptionC = new EditText(this);
        edtOptionC.setHint("Nhập đáp án C");
        edtOptionC.setPadding(12, 12, 12, 12);
        edtOptionC.setBackgroundColor(0xFFF8F8F8);
        edtOptionC.setLayoutParams(params);
        formLayout.addView(edtOptionC);

        // Option D
        TextView lblOptionD = new TextView(this);
        lblOptionD.setText("🅳 Đáp án D:");
        lblOptionD.setTextColor(0xFF333333);
        lblOptionD.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblOptionD);

        edtOptionD = new EditText(this);
        edtOptionD.setHint("Nhập đáp án D");
        edtOptionD.setPadding(12, 12, 12, 12);
        edtOptionD.setBackgroundColor(0xFFF8F8F8);
        edtOptionD.setLayoutParams(params);
        formLayout.addView(edtOptionD);

        // Correct Answer
        TextView lblCorrect = new TextView(this);
        lblCorrect.setText("✅ Đáp án đúng (A/B/C/D):");
        lblCorrect.setTextColor(0xFF333333);
        lblCorrect.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblCorrect);

        edtCorrectAnswer = new EditText(this);
        edtCorrectAnswer.setHint("Nhập A, B, C hoặc D");
        edtCorrectAnswer.setPadding(12, 12, 12, 12);
        edtCorrectAnswer.setBackgroundColor(0xFFE8F5E8);
        edtCorrectAnswer.setLayoutParams(params);
        formLayout.addView(edtCorrectAnswer);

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
        listTitle.setText("📋 Danh sách Câu hỏi");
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
                "SELECT id, question, option_a, option_b, option_c, option_d, correct_answer FROM TracNghiem ORDER BY created_date DESC",
                null
            );

            if (cursor.getCount() == 0) {
                TextView emptyText = new TextView(this);
                emptyText.setText("📭 Chưa có câu hỏi nào. Hãy thêm câu hỏi mới!");
                emptyText.setTextColor(0xFF757575);
                emptyText.setGravity(android.view.Gravity.CENTER);
                emptyText.setPadding(16, 32, 16, 32);
                questionListLayout.addView(emptyText);
            } else {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(0);
                    String question = cursor.getString(1);
                    String optionA = cursor.getString(2);
                    String optionB = cursor.getString(3);
                    String optionC = cursor.getString(4);
                    String optionD = cursor.getString(5);
                    String correctAnswer = cursor.getString(6);

                    createQuestionItem(id, question, optionA, optionB, optionC, optionD, correctAnswer);
                }
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách câu hỏi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createQuestionItem(int id, String question, String optionA, String optionB, String optionC, String optionD, String correctAnswer) {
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

        // Question
        TextView questionText = new TextView(this);
        questionText.setText("❓ " + question);
        questionText.setTextSize(14);
        questionText.setTextColor(0xFF333333);
        questionText.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(questionText);

        // Options
        TextView optionsText = new TextView(this);
        optionsText.setText("🅰️ " + optionA + "\n" +
                           "🅱️ " + optionB + "\n" +
                           "🅲 " + optionC + "\n" +
                           "🅳 " + optionD);
        optionsText.setTextSize(12);
        optionsText.setTextColor(0xFF666666);
        optionsText.setPadding(0, 8, 0, 8);
        itemLayout.addView(optionsText);

        // Correct answer
        TextView correctText = new TextView(this);
        correctText.setText("✅ Đáp án đúng: " + correctAnswer);
        correctText.setTextSize(12);
        correctText.setTextColor(0xFF4CAF50);
        correctText.setTypeface(null, android.graphics.Typeface.BOLD);
        correctText.setPadding(0, 0, 0, 8);
        itemLayout.addView(correctText);

        // Action buttons
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = createSmallButton("✏️ Sửa", 0xFF2196F3);
        btnEdit.setOnClickListener(v -> editQuestion(id, question, optionA, optionB, optionC, optionD, correctAnswer));
        actionLayout.addView(btnEdit);

        Button btnDelete = createSmallButton("🗑️ Xóa", 0xFFE53935);
        btnDelete.setOnClickListener(v -> confirmDeleteQuestion(id, question));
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
        String question = edtQuestion.getText().toString().trim();
        String optionA = edtOptionA.getText().toString().trim();
        String optionB = edtOptionB.getText().toString().trim();
        String optionC = edtOptionC.getText().toString().trim();
        String optionD = edtOptionD.getText().toString().trim();
        String correctAnswer = edtCorrectAnswer.getText().toString().trim().toUpperCase();

        // Validate inputs
        if (TextUtils.isEmpty(question) || TextUtils.isEmpty(optionA) ||
            TextUtils.isEmpty(optionB) || TextUtils.isEmpty(optionC) ||
            TextUtils.isEmpty(optionD) || TextUtils.isEmpty(correctAnswer)) {
            Toast.makeText(this, "❌ Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!correctAnswer.equals("A") && !correctAnswer.equals("B") &&
            !correctAnswer.equals("C") && !correctAnswer.equals("D")) {
            Toast.makeText(this, "❌ Đáp án đúng phải là A, B, C hoặc D!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            ContentValues values = new ContentValues();
            values.put("question", question);
            values.put("option_a", optionA);
            values.put("option_b", optionB);
            values.put("option_c", optionC);
            values.put("option_d", optionD);
            values.put("correct_answer", correctAnswer);

            if (editingQuestionId == -1) {
                // Thêm mới
                long result = database.insert("TracNghiem", null, values);
                if (result != -1) {
                    Toast.makeText(this, "✅ Đã thêm câu hỏi thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi thêm câu hỏi!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Cập nhật
                int result = database.update("TracNghiem", values, "id = ?", new String[]{String.valueOf(editingQuestionId)});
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

    private void editQuestion(int id, String question, String optionA, String optionB, String optionC, String optionD, String correctAnswer) {
        editingQuestionId = id;
        edtQuestion.setText(question);
        edtOptionA.setText(optionA);
        edtOptionB.setText(optionB);
        edtOptionC.setText(optionC);
        edtOptionD.setText(optionD);
        edtCorrectAnswer.setText(correctAnswer);

        tvStatus.setText("✏️ Chế độ: Đang sửa câu hỏi #" + id);
        tvStatus.setTextColor(0xFFFF9800);

        Toast.makeText(this, "📝 Đang sửa câu hỏi #" + id, Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteQuestion(int id, String question) {
        new AlertDialog.Builder(this)
            .setTitle("🗑️ Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa câu hỏi này?\n\n\"" + question + "\"")
            .setPositiveButton("Xóa", (dialog, which) -> deleteQuestion(id))
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void deleteQuestion(int id) {
        try {
            int result = database.delete("TracNghiem", "id = ?", new String[]{String.valueOf(id)});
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
        edtQuestion.setText("");
        edtOptionA.setText("");
        edtOptionB.setText("");
        edtOptionC.setText("");
        edtOptionD.setText("");
        edtCorrectAnswer.setText("");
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
