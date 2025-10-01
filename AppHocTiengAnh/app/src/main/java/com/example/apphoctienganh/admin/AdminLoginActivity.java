package com.example.apphoctienganh.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class AdminLoginActivity extends AppCompatActivity {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private EditText usernameEdit, passwordEdit;
    private Button loginButton, backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("🛠️ Đăng nhập Admin");

        // Kiểm tra nếu admin đã đăng nhập
        if (isAdminLoggedIn()) {
            navigateToAdmin();
            return;
        }

        createLayout();
    }

    private void createLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(40, 60, 40, 60);
        mainLayout.setBackgroundColor(0xFFE3F2FD);
        mainLayout.setGravity(android.view.Gravity.CENTER);

        // Header
        TextView headerTitle = new TextView(this);
        headerTitle.setText("🛠️ QUẢN TRỊ VIÊN");
        headerTitle.setTextSize(24);
        headerTitle.setTextColor(0xFF1565C0);
        headerTitle.setPadding(0, 0, 0, 20);
        headerTitle.setGravity(android.view.Gravity.CENTER);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        mainLayout.addView(headerTitle);

        TextView subTitle = new TextView(this);
        subTitle.setText("Vui lòng đăng nhập để truy cập hệ thống quản trị");
        subTitle.setTextSize(14);
        subTitle.setTextColor(0xFF424242);
        subTitle.setPadding(0, 0, 0, 40);
        subTitle.setGravity(android.view.Gravity.CENTER);
        mainLayout.addView(subTitle);

        // Login Card
        CardView loginCard = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 20);
        loginCard.setLayoutParams(cardParams);
        loginCard.setCardElevation(8);
        loginCard.setRadius(16);
        loginCard.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout cardLayout = new LinearLayout(this);
        cardLayout.setOrientation(LinearLayout.VERTICAL);
        cardLayout.setPadding(30, 30, 30, 30);

        // Username field
        TextView usernameLabel = new TextView(this);
        usernameLabel.setText("👤 Tên đăng nhập:");
        usernameLabel.setTextSize(14);
        usernameLabel.setTextColor(0xFF333333);
        usernameLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        usernameLabel.setPadding(0, 0, 0, 8);
        cardLayout.addView(usernameLabel);

        usernameEdit = new EditText(this);
        usernameEdit.setHint("Nhập tên đăng nhập admin");
        usernameEdit.setTextSize(16);
        usernameEdit.setPadding(16, 12, 16, 12);
        usernameEdit.setBackgroundColor(0xFFF5F5F5);
        LinearLayout.LayoutParams usernameParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        usernameParams.setMargins(0, 0, 0, 16);
        usernameEdit.setLayoutParams(usernameParams);
        cardLayout.addView(usernameEdit);

        // Password field
        TextView passwordLabel = new TextView(this);
        passwordLabel.setText("🔐 Mật khẩu:");
        passwordLabel.setTextSize(14);
        passwordLabel.setTextColor(0xFF333333);
        passwordLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        passwordLabel.setPadding(0, 0, 0, 8);
        cardLayout.addView(passwordLabel);

        passwordEdit = new EditText(this);
        passwordEdit.setHint("Nhập mật khẩu admin");
        passwordEdit.setTextSize(16);
        passwordEdit.setPadding(16, 12, 16, 12);
        passwordEdit.setBackgroundColor(0xFFF5F5F5);
        passwordEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams passwordParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        passwordParams.setMargins(0, 0, 0, 20);
        passwordEdit.setLayoutParams(passwordParams);
        cardLayout.addView(passwordEdit);

        // Login Button
        loginButton = new Button(this);
        loginButton.setText("🔑 ĐĂNG NHẬP ADMIN");
        loginButton.setTextSize(16);
        loginButton.setTextColor(0xFFFFFFFF);
        loginButton.setBackgroundColor(0xFF1976D2);
        loginButton.setPadding(20, 16, 20, 16);
        loginButton.setAllCaps(false);
        loginButton.setTypeface(null, android.graphics.Typeface.BOLD);
        loginButton.setOnClickListener(v -> performLogin());

        LinearLayout.LayoutParams loginParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        loginParams.setMargins(0, 0, 0, 12);
        loginButton.setLayoutParams(loginParams);
        cardLayout.addView(loginButton);

        // Register Link - Thêm link đăng ký admin
        TextView registerLink = new TextView(this);
        registerLink.setText("🆕 Đăng ký tài khoản Admin mới");
        registerLink.setTextSize(14);
        registerLink.setTextColor(0xFFE53935); // Màu đỏ
        registerLink.setPadding(0, 8, 0, 0);
        registerLink.setGravity(android.view.Gravity.CENTER);
        registerLink.setTypeface(null, android.graphics.Typeface.BOLD);

        // Thêm hiệu ứng underline
        registerLink.setPaintFlags(registerLink.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);

        // Thêm sự kiện click cho đăng ký
        registerLink.setOnClickListener(v -> {
            Toast.makeText(this, "🆕 Chuyển đến đăng ký Admin...", Toast.LENGTH_SHORT).show();
            showAdminRegistrationDialog();
        });

        LinearLayout.LayoutParams registerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        registerParams.setMargins(0, 0, 0, 8);
        registerLink.setLayoutParams(registerParams);
        cardLayout.addView(registerLink);

        loginCard.addView(cardLayout);
        mainLayout.addView(loginCard);

        // Info Card
        CardView infoCard = new CardView(this);
        LinearLayout.LayoutParams infoCardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        infoCardParams.setMargins(0, 0, 0, 20);
        infoCard.setLayoutParams(infoCardParams);
        infoCard.setCardElevation(4);
        infoCard.setRadius(12);
        infoCard.setCardBackgroundColor(0xFFFFF3E0);

        TextView infoText = new TextView(this);
                infoText.setTextSize(12);
        infoText.setTextColor(0xFF5D4037);
        infoText.setPadding(20, 16, 20, 16);
        infoText.setGravity(android.view.Gravity.CENTER);
        infoCard.addView(infoText);
        mainLayout.addView(infoCard);

        // Back Button
        backButton = new Button(this);
        backButton.setText("🏠 Quay lại Trang chủ");
        backButton.setTextSize(14);
        backButton.setTextColor(0xFFFFFFFF);
        backButton.setBackgroundColor(0xFF616161);
        backButton.setPadding(20, 12, 20, 12);
        backButton.setAllCaps(false);
        backButton.setOnClickListener(v -> finish());

        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        mainLayout.addView(backButton);

        setContentView(mainLayout);
    }

    private void performLogin() {
        String username = usernameEdit.getText().toString().trim();
        String password = passwordEdit.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "❌ Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
            // Đăng nhập thành công - sử dụng AdminAuthManager
            AdminAuthManager authManager = AdminAuthManager.getInstance(this);
            authManager.saveAdminSession(username);

            Toast.makeText(this, "✅ Đăng nhập Admin thành công!", Toast.LENGTH_SHORT).show();
            navigateToAdmin();
        } else {
            // Đăng nhập thất bại
            Toast.makeText(this, "❌ Tên đăng nhập hoặc mật khẩu không đúng!", Toast.LENGTH_LONG).show();
            passwordEdit.setText("");
        }
    }

    private boolean isAdminLoggedIn() {
        AdminAuthManager authManager = AdminAuthManager.getInstance(this);
        return authManager.isAdminLoggedIn();
    }

    private void navigateToAdmin() {
        Intent intent = new Intent(this, AdminActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Gọi super.onBackPressed() trước khi thực hiện logic tùy chỉnh
        super.onBackPressed();
        finish();
    }

    private void showAdminRegistrationDialog() {
        // Tạo dialog đăng ký admin
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("🆕 Đăng ký Admin mới");
        builder.setMessage("⚠️ Đăng ký tài khoản Admin mới\n\n" +
                          "Chức năng này cho phép tạo tài khoản Admin bổ sung.\n\n" +
                          "Bạn có muốn tiếp tục?");

        builder.setPositiveButton("✅ Tiếp tục", (dialog, which) -> {
            // Chuyển đến màn hình đăng ký admin (có thể tạo activity mới)
            showAdminRegistrationForm();
        });

        builder.setNegativeButton("❌ Hủy", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.create().show();
    }

    private void showAdminRegistrationForm() {
        // Tạo form đăng ký admin đơn giản
        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText("🆕 Đăng ký Admin mới");
        title.setTextSize(18);
        title.setTextColor(0xFFE53935);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(android.view.Gravity.CENTER);
        title.setPadding(0, 0, 0, 20);
        formLayout.addView(title);

        // Tên đăng nhập mới
        EditText newUsernameEdit = new EditText(this);
        newUsernameEdit.setHint("Nhập tên đăng nhập Admin mới");
        newUsernameEdit.setPadding(16, 12, 16, 12);
        newUsernameEdit.setBackgroundColor(0xFFF5F5F5);
        formLayout.addView(newUsernameEdit);

        // Mật khẩu mới
        EditText newPasswordEdit = new EditText(this);
        newPasswordEdit.setHint("Nhập mật khẩu mới");
        newPasswordEdit.setPadding(16, 12, 16, 12);
        newPasswordEdit.setBackgroundColor(0xFFF5F5F5);
        newPasswordEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams passwordParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        passwordParams.setMargins(0, 8, 0, 0);
        newPasswordEdit.setLayoutParams(passwordParams);
        formLayout.addView(newPasswordEdit);

        // Xác nhận mật khẩu
        EditText confirmPasswordEdit = new EditText(this);
        confirmPasswordEdit.setHint("Xác nhận mật khẩu");
        confirmPasswordEdit.setPadding(16, 12, 16, 12);
        confirmPasswordEdit.setBackgroundColor(0xFFF5F5F5);
        confirmPasswordEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams confirmParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        confirmParams.setMargins(0, 8, 0, 20);
        confirmPasswordEdit.setLayoutParams(confirmParams);
        formLayout.addView(confirmPasswordEdit);

        androidx.appcompat.app.AlertDialog.Builder formBuilder = new androidx.appcompat.app.AlertDialog.Builder(this);
        formBuilder.setView(formLayout);

        formBuilder.setPositiveButton("🔐 Tạo Admin", (dialog, which) -> {
            String newUsername = newUsernameEdit.getText().toString().trim();
            String newPassword = newPasswordEdit.getText().toString().trim();
            String confirmPassword = confirmPasswordEdit.getText().toString().trim();

            if (newUsername.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, "❌ Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPassword.length() < 6) {
                Toast.makeText(this, "❌ Mật khẩu phải có ít nhất 6 ký tự!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "❌ Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Lưu admin mới vào SharedPreferences
            saveNewAdmin(newUsername, newPassword);
        });

        formBuilder.setNegativeButton("❌ Hủy", (dialog, which) -> {
            dialog.dismiss();
        });

        formBuilder.create().show();
    }

    private void saveNewAdmin(String username, String password) {
        try {
            // Lưu admin mới vào SharedPreferences
            android.content.SharedPreferences adminPrefs = getSharedPreferences("AdminAccounts", MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = adminPrefs.edit();

            String adminKey = "admin_" + username;
            editor.putString(adminKey + "_username", username);
            editor.putString(adminKey + "_password", password);
            editor.putLong(adminKey + "_created", System.currentTimeMillis());

            boolean saved = editor.commit();

            if (saved) {
                Toast.makeText(this, "✅ Tạo tài khoản Admin '" + username + "' thành công!\n\n" +
                                   "Bạn có thể sử dụng tài khoản này để đăng nhập.", Toast.LENGTH_LONG).show();

                // Cập nhật thông tin đăng nhập để hiển thị admin mới
                updateInfoCard();
            } else {
                Toast.makeText(this, "❌ Có lỗi xảy ra khi tạo tài khoản Admin!", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "❌ Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateInfoCard() {
        // Refresh màn hình để hiển thị thông tin cập nhật
        recreate();
    }
}
