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

public class ListeningManagementActivity extends AppCompatActivity {

    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";
    private LinearLayout questionListLayout;
    private EditText edtAudioTitle, edtAudioUrl, edtTranscript, edtQuestion, edtAnswer;
    private TextView tvStatus;
    private int editingQuestionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("🎧 Quản lý Luyện nghe");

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
            // Tạo bảng luyện nghe nếu chưa tồn tại
            database.execSQL("CREATE TABLE IF NOT EXISTS LuyenNghe (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "audio_title TEXT NOT NULL, " +
                    "audio_url TEXT, " +
                    "transcript TEXT, " +
                    "question TEXT NOT NULL, " +
                    "answer TEXT NOT NULL, " +
                    "difficulty_level INTEGER DEFAULT 1, " +
                    "category TEXT DEFAULT 'General', " +
                    "duration_seconds INTEGER DEFAULT 0, " +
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
        headerText.setText("🎧 QUẢN LÝ LUYỆN NGHE");
        headerText.setTextSize(20);
        headerText.setTextColor(0xFF1976D2);
        headerText.setTypeface(null, android.graphics.Typeface.BOLD);
        headerText.setGravity(android.view.Gravity.CENTER);
        headerText.setPadding(0, 0, 0, 20);
        mainLayout.addView(headerText);

        // Instructions
        TextView instructionText = new TextView(this);
        instructionText.setText("💡 Hướng dẫn: Thêm file audio, transcript và câu hỏi để tạo bài luyện nghe hoàn chỉnh");
        instructionText.setTextSize(12);
        instructionText.setTextColor(0xFF666666);
        instructionText.setPadding(8, 8, 8, 8);
        instructionText.setBackgroundColor(0xFFF3E5F5);
        LinearLayout.LayoutParams instructionParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        instructionParams.setMargins(0, 0, 0, 16);
        instructionText.setLayoutParams(instructionParams);
        mainLayout.addView(instructionText);

        // Form thêm/sửa bài luyện nghe
        createListeningForm(mainLayout);

        // Danh sách bài luyện nghe
        createListeningListSection(mainLayout);

        scrollView.addView(mainLayout);
        setContentView(scrollView);
    }

    private void createListeningForm(LinearLayout parent) {
        CardView formCard = createCard();
        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(16, 16, 16, 16);

        TextView formTitle = new TextView(this);
        formTitle.setText("➕ Thêm/Sửa Bài luyện nghe");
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

        // Audio Title
        TextView lblTitle = new TextView(this);
        lblTitle.setText("🎵 Tiêu đề bài nghe:");
        lblTitle.setTextColor(0xFF333333);
        lblTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblTitle);

        edtAudioTitle = new EditText(this);
        edtAudioTitle.setHint("Ví dụ: Daily Conversation - At the Restaurant");
        edtAudioTitle.setPadding(12, 12, 12, 12);
        edtAudioTitle.setBackgroundColor(0xFFF8F8F8);
        edtAudioTitle.setLayoutParams(params);
        formLayout.addView(edtAudioTitle);

        // Audio URL
        TextView lblUrl = new TextView(this);
        lblUrl.setText("🔗 Đường dẫn file audio (URL):");
        lblUrl.setTextColor(0xFF333333);
        lblUrl.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblUrl);

        edtAudioUrl = new EditText(this);
        edtAudioUrl.setHint("https://example.com/audio.mp3 hoặc assets://audio_file.mp3");
        edtAudioUrl.setPadding(12, 12, 12, 12);
        edtAudioUrl.setBackgroundColor(0xFFE3F2FD);
        edtAudioUrl.setLayoutParams(params);
        formLayout.addView(edtAudioUrl);

        // Transcript
        TextView lblTranscript = new TextView(this);
        lblTranscript.setText("📝 Transcript (bản ghi chép):");
        lblTranscript.setTextColor(0xFF333333);
        lblTranscript.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblTranscript);

        edtTranscript = new EditText(this);
        edtTranscript.setHint("Nhập nội dung âm thanh bằng văn bản");
        edtTranscript.setPadding(12, 12, 12, 12);
        edtTranscript.setBackgroundColor(0xFFFFF8E1);
        edtTranscript.setMinLines(3);
        edtTranscript.setLayoutParams(params);
        formLayout.addView(edtTranscript);

        // Question
        TextView lblQuestion = new TextView(this);
        lblQuestion.setText("❓ Câu hỏi về bài nghe:");
        lblQuestion.setTextColor(0xFF333333);
        lblQuestion.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblQuestion);

        edtQuestion = new EditText(this);
        edtQuestion.setHint("Ví dụ: What did the customer order?");
        edtQuestion.setPadding(12, 12, 12, 12);
        edtQuestion.setBackgroundColor(0xFFF8F8F8);
        edtQuestion.setMinLines(2);
        edtQuestion.setLayoutParams(params);
        formLayout.addView(edtQuestion);

        // Answer
        TextView lblAnswer = new TextView(this);
        lblAnswer.setText("✅ Đáp án đúng:");
        lblAnswer.setTextColor(0xFF333333);
        lblAnswer.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblAnswer);

        edtAnswer = new EditText(this);
        edtAnswer.setHint("Ví dụ: A hamburger and fries");
        edtAnswer.setPadding(12, 12, 12, 12);
        edtAnswer.setBackgroundColor(0xFFE8F5E8);
        edtAnswer.setLayoutParams(params);
        formLayout.addView(edtAnswer);

        // Buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        Button btnSave = createButton("💾 Lưu", 0xFF4CAF50);
        btnSave.setOnClickListener(v -> saveListeningExercise());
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

    private void createListeningListSection(LinearLayout parent) {
        CardView listCard = createCard();
        LinearLayout listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(16, 16, 16, 16);

        TextView listTitle = new TextView(this);
        listTitle.setText("📋 Danh sách Bài luyện nghe");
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
                "SELECT id, audio_title, audio_url, transcript, question, answer FROM LuyenNghe ORDER BY created_date DESC",
                null
            );

            if (cursor.getCount() == 0) {
                TextView emptyText = new TextView(this);
                emptyText.setText("📭 Chưa có bài luyện nghe nào. Hãy thêm bài luyện nghe mới!");
                emptyText.setTextColor(0xFF757575);
                emptyText.setGravity(android.view.Gravity.CENTER);
                emptyText.setPadding(16, 32, 16, 32);
                questionListLayout.addView(emptyText);
            } else {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(0);
                    String audioTitle = cursor.getString(1);
                    String audioUrl = cursor.getString(2);
                    String transcript = cursor.getString(3);
                    String question = cursor.getString(4);
                    String answer = cursor.getString(5);

                    createListeningItem(id, audioTitle, audioUrl, transcript, question, answer);
                }
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách bài luyện nghe: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createListeningItem(int id, String audioTitle, String audioUrl, String transcript, String question, String answer) {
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

        // Title
        TextView titleText = new TextView(this);
        titleText.setText("🎵 " + audioTitle);
        titleText.setTextSize(14);
        titleText.setTextColor(0xFF333333);
        titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(titleText);

        // Audio URL
        if (!TextUtils.isEmpty(audioUrl)) {
            TextView urlText = new TextView(this);
            String displayUrl = audioUrl.length() > 50 ? audioUrl.substring(0, 50) + "..." : audioUrl;
            urlText.setText("🔗 " + displayUrl);
            urlText.setTextSize(11);
            urlText.setTextColor(0xFF2196F3);
            urlText.setPadding(0, 4, 0, 4);
            itemLayout.addView(urlText);
        }

        // Question
        TextView questionText = new TextView(this);
        questionText.setText("❓ " + question);
        questionText.setTextSize(12);
        questionText.setTextColor(0xFF666666);
        questionText.setPadding(0, 4, 0, 4);
        itemLayout.addView(questionText);

        // Answer
        TextView answerText = new TextView(this);
        answerText.setText("✅ Đáp án: " + answer);
        answerText.setTextSize(12);
        answerText.setTextColor(0xFF4CAF50);
        answerText.setTypeface(null, android.graphics.Typeface.BOLD);
        answerText.setPadding(0, 4, 0, 8);
        itemLayout.addView(answerText);

        // Transcript preview
        if (!TextUtils.isEmpty(transcript)) {
            TextView transcriptText = new TextView(this);
            String displayTranscript = transcript.length() > 100 ? transcript.substring(0, 100) + "..." : transcript;
            transcriptText.setText("📝 " + displayTranscript);
            transcriptText.setTextSize(11);
            transcriptText.setTextColor(0xFF999999);
            transcriptText.setPadding(0, 0, 0, 8);
            itemLayout.addView(transcriptText);
        }

        // Action buttons
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = createSmallButton("✏️ Sửa", 0xFF2196F3);
        btnEdit.setOnClickListener(v -> editListeningExercise(id, audioTitle, audioUrl, transcript, question, answer));
        actionLayout.addView(btnEdit);

        Button btnDelete = createSmallButton("🗑️ Xóa", 0xFFE53935);
        btnDelete.setOnClickListener(v -> confirmDeleteListeningExercise(id, audioTitle));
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

    private void saveListeningExercise() {
        String audioTitle = edtAudioTitle.getText().toString().trim();
        String audioUrl = edtAudioUrl.getText().toString().trim();
        String transcript = edtTranscript.getText().toString().trim();
        String question = edtQuestion.getText().toString().trim();
        String answer = edtAnswer.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(audioTitle) || TextUtils.isEmpty(question) || TextUtils.isEmpty(answer)) {
            Toast.makeText(this, "❌ Vui lòng nhập tiêu đề, câu hỏi và đáp án!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            ContentValues values = new ContentValues();
            values.put("audio_title", audioTitle);
            values.put("audio_url", audioUrl.isEmpty() ? null : audioUrl);
            values.put("transcript", transcript.isEmpty() ? null : transcript);
            values.put("question", question);
            values.put("answer", answer);

            if (editingQuestionId == -1) {
                // Thêm mới
                long result = database.insert("LuyenNghe", null, values);
                if (result != -1) {
                    Toast.makeText(this, "✅ Đã thêm bài luyện nghe thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi thêm bài luyện nghe!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Cập nhật
                int result = database.update("LuyenNghe", values, "id = ?", new String[]{String.valueOf(editingQuestionId)});
                if (result > 0) {
                    Toast.makeText(this, "✅ Đã cập nhật bài luyện nghe thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "❌ Lỗi cập nhật bài luyện nghe!", Toast.LENGTH_SHORT).show();
                }
            }

            clearForm();
            loadQuestionList();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi lưu bài luyện nghe: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void editListeningExercise(int id, String audioTitle, String audioUrl, String transcript, String question, String answer) {
        editingQuestionId = id;
        edtAudioTitle.setText(audioTitle);
        edtAudioUrl.setText(audioUrl != null ? audioUrl : "");
        edtTranscript.setText(transcript != null ? transcript : "");
        edtQuestion.setText(question);
        edtAnswer.setText(answer);

        tvStatus.setText("✏️ Chế độ: Đang sửa bài \"" + audioTitle + "\"");
        tvStatus.setTextColor(0xFFFF9800);

        Toast.makeText(this, "📝 Đang sửa bài luyện nghe: " + audioTitle, Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteListeningExercise(int id, String audioTitle) {
        new AlertDialog.Builder(this)
            .setTitle("🗑️ Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa bài luyện nghe \"" + audioTitle + "\"?\n\n" +
                       "Thao tác này không thể hoàn tác!")
            .setPositiveButton("Xóa", (dialog, which) -> deleteListeningExercise(id, audioTitle))
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void deleteListeningExercise(int id, String audioTitle) {
        try {
            int result = database.delete("LuyenNghe", "id = ?", new String[]{String.valueOf(id)});
            if (result > 0) {
                Toast.makeText(this, "✅ Đã xóa bài luyện nghe \"" + audioTitle + "\"", Toast.LENGTH_SHORT).show();
                loadQuestionList();
            } else {
                Toast.makeText(this, "❌ Lỗi xóa bài luyện nghe!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi xóa bài luyện nghe: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editingQuestionId = -1;
        edtAudioTitle.setText("");
        edtAudioUrl.setText("");
        edtTranscript.setText("");
        edtQuestion.setText("");
        edtAnswer.setText("");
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
