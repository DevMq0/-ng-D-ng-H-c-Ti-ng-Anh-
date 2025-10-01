package com.example.apphoctienganh.taikhoan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.R;
import com.example.apphoctienganh.database.Database;

public class ForgotPasswordActivity extends AppCompatActivity {

    private static final String TAG = "ForgotPasswordActivity";
    private EditText edtEmail;
    private LinearLayout btnResetPassword;
    private ImageView imgBack;
    private TextView txtBackToLogin;
    private SharedPreferences sharedPreferences;
    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Log.d(TAG, "Starting ForgotPasswordActivity onCreate");
            setContentView(R.layout.activity_forgot_password);

            // Khởi tạo SharedPreferences
            sharedPreferences = getSharedPreferences("UserAccounts", MODE_PRIVATE);

            initViews();
            setupClickListeners();

            // Set title
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("🔑 Quên mật khẩu");
            } else {
                setTitle("🔑 Quên mật khẩu");
            }

            Log.d(TAG, "ForgotPasswordActivity onCreate completed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error in ForgotPasswordActivity onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Có lỗi xảy ra khi khởi tạo màn hình quên mật khẩu", Toast.LENGTH_SHORT).show();
        }
    }

    private void initViews() {
        try {
            Log.d(TAG, "Initializing views");
            edtEmail = findViewById(R.id.etEmailForgot);
            btnResetPassword = findViewById(R.id.btnResetPass);
            imgBack = findViewById(R.id.imgBack);
            txtBackToLogin = findViewById(R.id.txtBackToLogin);

            Log.d(TAG, "Views initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
        }
    }

    private void setupClickListeners() {
        try {
            Log.d(TAG, "Setting up click listeners");

            if (imgBack != null) {
                imgBack.setOnClickListener(v -> {
                    Log.d(TAG, "Back button clicked");
                    navigateBackToLogin();
                });
            }

            if (btnResetPassword != null) {
                btnResetPassword.setOnClickListener(v -> {
                    Log.d(TAG, "Reset password button clicked");
                    resetPassword();
                });
            }

            if (txtBackToLogin != null) {
                txtBackToLogin.setOnClickListener(v -> {
                    Log.d(TAG, "Back to login link clicked");
                    navigateBackToLogin();
                });
            }

            Log.d(TAG, "Click listeners set up successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners: " + e.getMessage(), e);
        }
    }

    private void resetPassword() {
        try {
            String email = edtEmail.getText().toString().trim();

            // Validate input
            if (TextUtils.isEmpty(email)) {
                edtEmail.setError("Vui lòng nhập địa chỉ email");
                edtEmail.requestFocus();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.setError("Địa chỉ email không hợp lệ");
                edtEmail.requestFocus();
                return;
            }

            // Check if email exists
            if (checkEmailExists(email)) {
                // Simulate sending reset email
                Toast.makeText(this, "📧 Liên kết đặt lại mật khẩu đã được gửi đến email: " + email,
                    Toast.LENGTH_LONG).show();

                // For demo, show demo password info
                showDemoPasswordInfo(email);

                // Navigate back to login after delay
                edtEmail.postDelayed(() -> navigateBackToLogin(), 3000);
            } else {
                Toast.makeText(this, "❌ Email này chưa được đăng ký trong hệ thống",
                    Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in resetPassword: " + e.getMessage(), e);
            Toast.makeText(this, "Có lỗi xảy ra khi xử lý yêu cầu", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean checkEmailExists(String email) {
        try {
            // Check in database first
            if (checkEmailInDatabase(email)) {
                return true;
            }

            // Check in SharedPreferences
            if (checkEmailInSharedPreferences(email)) {
                return true;
            }

            // Check demo accounts
            return checkDemoEmail(email);

        } catch (Exception e) {
            Log.e(TAG, "Error checking email existence: " + e.getMessage(), e);
            return false;
        }
    }

    private boolean checkEmailInDatabase(String email) {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            Cursor cursor = database.rawQuery("SELECT Email FROM User WHERE Email = ?",
                new String[]{email});
            boolean exists = cursor.moveToFirst();
            cursor.close();
            return exists;
        } catch (Exception e) {
            Log.e(TAG, "Error checking email in database: " + e.getMessage(), e);
            return false;
        }
    }

    private boolean checkEmailInSharedPreferences(String email) {
        try {
            String userKey = "user_" + email;
            return sharedPreferences.contains(userKey + "_email") ||
                   sharedPreferences.contains(userKey + "_password");
        } catch (Exception e) {
            Log.e(TAG, "Error checking email in SharedPreferences: " + e.getMessage(), e);
            return false;
        }
    }

    private boolean checkDemoEmail(String email) {
        return email.equals("admin@example.com") ||
               email.equals("user@example.com") ||
               email.equals("test@example.com");
    }

    private void showDemoPasswordInfo(String email) {
        try {
            if (checkDemoEmail(email)) {
                String message = "🧪 Đây là tài khoản demo!\n" +
                               "Mật khẩu mặc định: 123456\n" +
                               "Bạn có thể sử dụng ngay để đăng nhập.";
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error showing demo info: " + e.getMessage(), e);
        }
    }

    private void navigateBackToLogin() {
        try {
            Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating back to login: " + e.getMessage(), e);
            finish(); // Fallback: just close this activity
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateBackToLogin();
    }
}
