package com.example.apphoctienganh.hoctuvung;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.apphoctienganh.MainActivity;

import java.util.Arrays;
import java.util.List;

public class HocTuVungTestActivity extends AppCompatActivity {

    private List<String[]> vocabularyData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setTitle("Học từ vựng");

            // Khởi tạo dữ liệu từ vựng
            initVocabularyData();

            // Tạo layout
            createLayout();

            Toast.makeText(this, "Chào mừng đến với học từ vựng!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initVocabularyData() {
        vocabularyData = Arrays.asList(
            new String[]{"Hello", "Xin chào", "Lời chào hỏi thông dụng"},
            new String[]{"Good morning", "Chào buổi sáng", "Lời chào vào buổi sáng"},
            new String[]{"Thank you", "Cảm ơn", "Lời cảm ơn"},
            new String[]{"Please", "Làm ơn", "Lời xin phép lịch sự"},
            new String[]{"Sorry", "Xin lỗi", "Lời xin lỗi"},
            new String[]{"Goodbye", "Tạm biệt", "Lời chào tạm biệt"},
            new String[]{"Yes", "Có/Vâng", "Từ đồng ý"},
            new String[]{"No", "Không", "Từ phủ định"},
            new String[]{"Water", "Nước", "Chất lỏng cần thiết cho sự sống"},
            new String[]{"Food", "Thức ăn", "Đồ ăn nuôi dưỡng cơ thể"}
        );
    }

    private void createLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(24, 24, 24, 24);
        mainLayout.setBackgroundColor(0xFFF5F5F5);

        // Header
        TextView headerTitle = new TextView(this);
        headerTitle.setText("📚 HỌC TỪ VỰNG TIẾNG ANH");
        headerTitle.setTextSize(20);
        headerTitle.setTextColor(0xFF2E7D32);
        headerTitle.setPadding(0, 0, 0, 24);
        headerTitle.setGravity(android.view.Gravity.CENTER);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        mainLayout.addView(headerTitle);

        TextView subTitle = new TextView(this);
        subTitle.setText("Từ vựng cơ bản hàng ngày");
        subTitle.setTextSize(16);
        subTitle.setTextColor(0xFF666666);
        subTitle.setPadding(0, 0, 0, 32);
        subTitle.setGravity(android.view.Gravity.CENTER);
        mainLayout.addView(subTitle);

        // Vocabulary cards
        for (int i = 0; i < vocabularyData.size(); i++) {
            String[] vocab = vocabularyData.get(i);
            CardView card = createVocabularyCard(vocab[0], vocab[1], vocab[2], i + 1);
            mainLayout.addView(card);
        }

        // Statistics section
        LinearLayout statsLayout = new LinearLayout(this);
        statsLayout.setOrientation(LinearLayout.HORIZONTAL);
        statsLayout.setPadding(16, 32, 16, 16);
        statsLayout.setGravity(android.view.Gravity.CENTER);

        TextView statsText = new TextView(this);
        statsText.setText("📊 Tổng số từ: " + vocabularyData.size() + " | Đã học: 0 | Còn lại: " + vocabularyData.size());
        statsText.setTextSize(14);
        statsText.setTextColor(0xFF1976D2);
        statsText.setPadding(16, 16, 16, 16);
        statsText.setBackgroundColor(0xFFE3F2FD);
        statsLayout.addView(statsText);
        mainLayout.addView(statsLayout);

        // Action buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setPadding(16, 16, 16, 16);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        Button practiceBtn = createButton("🎯 Luyện tập", 0xFF4CAF50);
        practiceBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng luyện tập từ vựng sẽ được thêm sau!", Toast.LENGTH_LONG).show();
        });

        Button testBtn = createButton("📝 Kiểm tra", 0xFFFF9800);
        testBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Chức năng kiểm tra từ vựng sẽ được thêm sau!", Toast.LENGTH_LONG).show();
        });

        buttonLayout.addView(practiceBtn);

        // Add margin between buttons
        View spacer = new View(this);
        LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(32, 0);
        spacer.setLayoutParams(spacerParams);
        buttonLayout.addView(spacer);

        buttonLayout.addView(testBtn);
        mainLayout.addView(buttonLayout);

        // Back button
        Button backButton = createButton("🏠 Quay về trang chủ", 0xFF2196F3);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        backParams.setMargins(32, 24, 32, 0);
        backButton.setLayoutParams(backParams);
        mainLayout.addView(backButton);

        setContentView(mainLayout);
    }

    private CardView createVocabularyCard(String english, String vietnamese, String meaning, int index) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);
        card.setCardElevation(4);
        card.setRadius(12);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setPadding(20, 16, 20, 16);

        // Number and English word
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView numberText = new TextView(this);
        numberText.setText(String.valueOf(index));
        numberText.setTextSize(14);
        numberText.setTextColor(0xFFFFFFFF);
        numberText.setPadding(12, 6, 12, 6);
        numberText.setBackgroundColor(0xFF2196F3);
        numberText.setGravity(android.view.Gravity.CENTER);

        TextView englishText = new TextView(this);
        englishText.setText(" " + english);
        englishText.setTextSize(18);
        englishText.setTextColor(0xFF1976D2);
        englishText.setTypeface(null, android.graphics.Typeface.BOLD);

        headerLayout.addView(numberText);
        headerLayout.addView(englishText);
        cardContent.addView(headerLayout);

        // Vietnamese translation
        TextView vietnameseText = new TextView(this);
        vietnameseText.setText("🇻🇳 " + vietnamese);
        vietnameseText.setTextSize(16);
        vietnameseText.setTextColor(0xFF388E3C);
        vietnameseText.setPadding(0, 8, 0, 4);
        vietnameseText.setTypeface(null, android.graphics.Typeface.BOLD);
        cardContent.addView(vietnameseText);

        // Meaning
        TextView meaningText = new TextView(this);
        meaningText.setText("💡 " + meaning);
        meaningText.setTextSize(14);
        meaningText.setTextColor(0xFF666666);
        meaningText.setPadding(0, 4, 0, 0);
        cardContent.addView(meaningText);

        card.addView(cardContent);

        // Add click listener for pronunciation
        card.setOnClickListener(v -> {
            Toast.makeText(this, "🔊 Phát âm: " + english + " [" + vietnamese + "]", Toast.LENGTH_SHORT).show();
        });

        return card;
    }

    private Button createButton(String text, int backgroundColor) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(backgroundColor);
        button.setPadding(24, 16, 24, 16);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        );
        button.setLayoutParams(params);

        return button;
    }
}
