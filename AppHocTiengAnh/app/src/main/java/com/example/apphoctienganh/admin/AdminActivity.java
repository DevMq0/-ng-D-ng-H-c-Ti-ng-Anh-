package com.example.apphoctienganh.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.apphoctienganh.MainActivity;

public class AdminActivity extends AppCompatActivity {

    private AdminAuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("🛠️ Giao diện Admin - Quản lý App");

        try {
            authManager = AdminAuthManager.getInstance(this);

            // Kiểm tra xác thực admin trước khi cho phép truy cập
            if (!authManager.isAdminLoggedIn()) {
                Toast.makeText(this, "❌ Bạn cần đăng nhập Admin để truy cập!", Toast.LENGTH_LONG).show();
                redirectToAdminLogin();
                return;
            }

            // Gia hạn session khi truy cập
            authManager.refreshAdminSession();

            createLayout();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi khởi tạo giao diện admin: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void createLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(20, 20, 20, 20);
        mainLayout.setBackgroundColor(0xFFF5F5F5);

        // Admin Header
        createAdminHeader(mainLayout);

        // System Info Card
        createSystemInfoCard(mainLayout);

        // Content Management Section
        createContentManagementCard(mainLayout);

        // System Actions Section
        createSystemActionsCard(mainLayout);

        // Navigation Section
        createNavigationCard(mainLayout);

        setContentView(mainLayout);
    }

    private void createAdminHeader(LinearLayout parent) {
        CardView headerCard = createCard();
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.VERTICAL);
        headerLayout.setPadding(16, 16, 16, 16);

        TextView welcomeText = new TextView(this);
        String username = authManager.getLoggedInAdminUsername();
        welcomeText.setText("🛠️ CHÀO MỪNG ADMIN: " + (username != null ? username.toUpperCase() : "UNKNOWN"));
        welcomeText.setTextSize(18);
        welcomeText.setTextColor(0xFF1976D2);
        welcomeText.setTypeface(null, android.graphics.Typeface.BOLD);
        welcomeText.setGravity(android.view.Gravity.CENTER);
        headerLayout.addView(welcomeText);

        TextView sessionInfo = new TextView(this);
        long timeRemaining = authManager.getSessionTimeRemaining();
        long hoursLeft = timeRemaining / (60 * 60 * 1000);
        long minutesLeft = (timeRemaining % (60 * 60 * 1000)) / (60 * 1000);
        sessionInfo.setText("⏰ Session còn lại: " + hoursLeft + "h " + minutesLeft + "m");
        sessionInfo.setTextSize(12);
        sessionInfo.setTextColor(0xFF666666);
        sessionInfo.setGravity(android.view.Gravity.CENTER);
        sessionInfo.setPadding(0, 8, 0, 0);
        headerLayout.addView(sessionInfo);

        headerCard.addView(headerLayout);
        parent.addView(headerCard);
    }

    private void createSystemInfoCard(LinearLayout parent) {
        CardView infoCard = createCard();
        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        infoLayout.setPadding(16, 16, 16, 16);

        TextView infoTitle = new TextView(this);
        infoTitle.setText("📊 Thông tin Hệ thống");
        infoTitle.setTextSize(16);
        infoTitle.setTextColor(0xFF1976D2);
        infoTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        infoTitle.setPadding(0, 0, 0, 12);
        infoLayout.addView(infoTitle);

        TextView infoText = new TextView(this);
        infoText.setText("✅ Hệ thống hoạt động bình thường\n" +
                        "📱 Ứng dụng: Học Tiếng Anh v1.0\n" +
                        "🎯 Trạng thái: Đang phát triển\n" +
                        "👥 Quyền: Quản trị viên toàn quyền");
        infoText.setTextSize(12);
        infoText.setTextColor(0xFF333333);
        infoText.setPadding(8, 8, 8, 8);
        infoText.setBackgroundColor(0xFFF0F8FF);
        infoLayout.addView(infoText);

        infoCard.addView(infoLayout);
        parent.addView(infoCard);
    }

    private void createContentManagementCard(LinearLayout parent) {
        CardView contentCard = createCard();
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(16, 16, 16, 16);

        TextView contentTitle = new TextView(this);
        contentTitle.setText("📚 Quản lý Nội dung");
        contentTitle.setTextSize(16);
        contentTitle.setTextColor(0xFF1976D2);
        contentTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        contentTitle.setPadding(0, 0, 0, 12);
        contentLayout.addView(contentTitle);

        // Quản lý từ vựng - Đã hoạt động
        Button vocabBtn = createButton("📖 Quản lý Từ vựng", 0xFF4CAF50);
        vocabBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(this, VocabularyManagementActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "❌ Lỗi mở quản lý từ vựng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        contentLayout.addView(vocabBtn);

        // Quản lý trắc nghiệm - Đã hoạt động
        Button quizBtn = createButton("📝 Quản lý Trắc nghiệm", 0xFF2196F3);
        quizBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(this, MultipleChoiceManagementActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "❌ Lỗi mở quản lý trắc nghiệm: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        contentLayout.addView(quizBtn);

        // Quản lý điền khuyết - Đã hoạt động
        Button fillBlanksBtn = createButton("📄 Quản lý Điền khuyết", 0xFF795548);
        fillBlanksBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(this, FillBlanksManagementActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "❌ Lỗi mở quản lý điền khuyết: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        contentLayout.addView(fillBlanksBtn);

        // Quản lý luyện nghe - Đã hoạt động
        Button listeningBtn = createButton("🎧 Quản lý Luyện nghe", 0xFF9C27B0);
        listeningBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(this, ListeningManagementActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "❌ Lỗi mở quản lý luyện nghe: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        contentLayout.addView(listeningBtn);

        // Quản lý sắp xếp câu - Đã hoạt động
        Button sentenceBtn = createButton("🔤 Quản lý Sắp xếp câu", 0xFFFF9800);
        sentenceBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(this, SentenceArrangementManagementActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "❌ Lỗi mở quản lý sắp xếp câu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        contentLayout.addView(sentenceBtn);

        contentCard.addView(contentLayout);
        parent.addView(contentCard);
    }

    private void createSystemActionsCard(LinearLayout parent) {
        CardView actionsCard = createCard();
        LinearLayout actionsLayout = new LinearLayout(this);
        actionsLayout.setOrientation(LinearLayout.VERTICAL);
        actionsLayout.setPadding(16, 16, 16, 16);

        TextView actionsTitle = new TextView(this);
        actionsTitle.setText("⚙️ Hành động Hệ thống");
        actionsTitle.setTextSize(16);
        actionsTitle.setTextColor(0xFF1976D2);
        actionsTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        actionsTitle.setPadding(0, 0, 0, 12);
        actionsLayout.addView(actionsTitle);

        Button refreshBtn = createButton("🔄 Làm mới Session", 0xFF009688);
        refreshBtn.setOnClickListener(v -> {
            authManager.refreshAdminSession();
            Toast.makeText(this, "✅ Đã làm mới session admin!", Toast.LENGTH_SHORT).show();
            recreate(); // Refresh the activity
        });
        actionsLayout.addView(refreshBtn);

        Button logoutBtn = createButton("🚪 Đăng xuất Admin", 0xFFE53935);
        logoutBtn.setOnClickListener(v -> showLogoutConfirmation());
        actionsLayout.addView(logoutBtn);

        actionsCard.addView(actionsLayout);
        parent.addView(actionsCard);
    }

    private void createNavigationCard(LinearLayout parent) {
        CardView navCard = createCard();
        LinearLayout navLayout = new LinearLayout(this);
        navLayout.setOrientation(LinearLayout.VERTICAL);
        navLayout.setPadding(16, 16, 16, 16);

        TextView navTitle = new TextView(this);
        navTitle.setText("🧭 Điều hướng");
        navTitle.setTextSize(16);
        navTitle.setTextColor(0xFF1976D2);
        navTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        navTitle.setPadding(0, 0, 0, 12);
        navLayout.addView(navTitle);

        Button backToMainBtn = createButton("🏠 Về Trang chủ", 0xFF616161);
        backToMainBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        });
        navLayout.addView(backToMainBtn);

        navCard.addView(navLayout);
        parent.addView(navCard);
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

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        buttonParams.setMargins(0, 0, 0, 8);
        button.setLayoutParams(buttonParams);

        return button;
    }

    private void showComingSoonDialog(String feature) {
        new AlertDialog.Builder(this)
            .setTitle("🚧 Tính năng đang phát triển")
            .setMessage("Tính năng \"" + feature + "\" đang được phát triển và sẽ có trong phiên bản tiếp theo.\n\n" +
                       "Hiện tại bạn có thể sử dụng các tính năng cơ bản khác.")
            .setPositiveButton("Đã hiểu", null)
            .show();
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("🚪 Xác nhận Đăng xuất")
            .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản Admin?")
            .setPositiveButton("Đăng xuất", (dialog, which) -> {
                authManager.clearAdminSession();
                Toast.makeText(this, "✅ Đã đăng xuất Admin thành công!", Toast.LENGTH_SHORT).show();
                redirectToAdminLogin();
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Kiểm tra session khi activity resume
        if (!authManager.isAdminLoggedIn()) {
            Toast.makeText(this, "⏰ Session admin đã hết hạn!", Toast.LENGTH_SHORT).show();
            redirectToAdminLogin();
        }
    }

    @Override
    public void onBackPressed() {
        // Xác nhận trước khi thoát
        new AlertDialog.Builder(this)
            .setTitle("🏠 Thoát giao diện Admin")
            .setMessage("Bạn có muốn thoát khỏi giao diện Admin và về trang chủ?")
            .setPositiveButton("Về trang chủ", (dialog, which) -> {
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("Ở lại", null)
            .show();
    }
}
