package com.example.apphoctienganh.taikhoan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;
import com.example.apphoctienganh.database.Database;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private EditText edtUsernameOrEmail, edtPassword;
    private LinearLayout btnLogin;
    private TextView txtForgotPassword, txtRegister;
    private SharedPreferences sharedPreferences;
    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Log.d(TAG, "Starting LoginActivity onCreate");
            setContentView(R.layout.activity_login);

            // Khởi tạo SharedPreferences để lưu trữ thông tin đăng nhập
            sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

            // Kiểm tra xem user đã đăng nhập trước đó chưa
            if (isLoggedIn()) {
                Log.d(TAG, "User already logged in, navigating to MainActivity");
                navigateToMain();
                return;
            }

            Log.d(TAG, "User not logged in, showing login screen");
            initViews();
            setupClickListeners();

        } catch (Exception e) {
            Log.e(TAG, "Error in LoginActivity onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Có lỗi xảy ra khi khởi tạo màn hình đăng nhập", Toast.LENGTH_SHORT).show();
        }
    }

    private void initViews() {
        try {
            Log.d(TAG, "Initializing views");
            edtUsernameOrEmail = findViewById(R.id.edtEmail);
            edtPassword = findViewById(R.id.edtPassword);
            btnLogin = findViewById(R.id.btnLogin);
            txtForgotPassword = findViewById(R.id.txtForgotPassword);
            txtRegister = findViewById(R.id.txtRegister);

            // Set title
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("🔐 Đăng nhập");
            } else {
                setTitle("🔐 Đăng nhập");
            }

            Log.d(TAG, "Views initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
        }
    }

    private void setupClickListeners() {
        try {
            Log.d(TAG, "Setting up click listeners");

            if (btnLogin != null) {
                btnLogin.setOnClickListener(v -> {
                    Log.d(TAG, "Login button clicked");
                    performLogin();
                });
            }

            if (txtForgotPassword != null) {
                txtForgotPassword.setOnClickListener(v -> {
                    Log.d(TAG, "Forgot password clicked");
                    try {
                        Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
                        startActivity(intent);
                        Log.d(TAG, "Successfully navigated to ForgotPasswordActivity");
                    } catch (Exception e) {
                        Log.e(TAG, "Error navigating to ForgotPasswordActivity: " + e.getMessage(), e);
                        Toast.makeText(this, "Không thể mở màn hình quên mật khẩu. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (txtRegister != null) {
                txtRegister.setOnClickListener(v -> {
                    Log.d(TAG, "Register link clicked");
                    try {
                        Toast.makeText(this, "🆕 Chuyển đến màn hình đăng ký...", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                        startActivity(intent);
                        Log.d(TAG, "Successfully navigated to SignupActivity");
                    } catch (Exception e) {
                        Log.e(TAG, "Error navigating to SignupActivity: " + e.getMessage(), e);
                        Toast.makeText(this, "❌ Không thể mở màn hình đăng ký. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            Log.d(TAG, "Click listeners set up successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners: " + e.getMessage(), e);
        }
    }

    private void performLogin() {
        String usernameOrEmail = edtUsernameOrEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        // Validate input
        if (TextUtils.isEmpty(usernameOrEmail)) {
            edtUsernameOrEmail.setError("Vui lòng nhập tên đăng nhập hoặc email");
            edtUsernameOrEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            edtPassword.requestFocus();
            return;
        }

        // Kiểm tra độ dài tối thiểu
        if (password.length() < 6) {
            edtPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            edtPassword.requestFocus();
            return;
        }

        // Xác thực thông tin đăng nhập
        if (isValidCredentials(usernameOrEmail, password)) {
            // Lưu trạng thái đăng nhập
            saveLoginState(usernameOrEmail);

            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
            navigateToMain();
        } else {
            Toast.makeText(this, "Tên đăng nhập/Email hoặc mật khẩu không đúng!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidCredentials(String usernameOrEmail, String password) {
        try {
            // Kiểm tra trong database trước
            if (checkCredentialsInDatabase(usernameOrEmail, password)) {
                return true;
            }

            // Fallback: ki���m tra trong SharedPreferences
            return checkCredentialsInSharedPreferences(usernameOrEmail, password);

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: sử dụng tài khoản demo
            return checkDemoAccount(usernameOrEmail, password);
        }
    }

    private boolean checkCredentialsInDatabase(String usernameOrEmail, String password) {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);

            String query;
            String[] selectionArgs;

            // Kiểm tra xem input là email hay username
            if (isEmail(usernameOrEmail)) {
                // Tìm kiếm theo email
                query = "SELECT * FROM User WHERE Email = ? AND MatKhau = ?";
                selectionArgs = new String[]{usernameOrEmail, password};
            } else {
                // Tìm kiếm theo username (có thể là UserID hoặc TenDangNhap)
                query = "SELECT * FROM User WHERE (UserID = ? OR TenDangNhap = ?) AND MatKhau = ?";
                selectionArgs = new String[]{usernameOrEmail, usernameOrEmail, password};
            }

            Cursor cursor = database.rawQuery(query, selectionArgs);
            boolean isValid = cursor.moveToFirst();

            cursor.close();
            return isValid;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean checkCredentialsInSharedPreferences(String usernameOrEmail, String password) {
        try {
            SharedPreferences userPrefs = getSharedPreferences("UserAccounts", MODE_PRIVATE);

            // Nếu là email, tìm trực tiếp
            if (isEmail(usernameOrEmail)) {
                String userKey = "user_" + usernameOrEmail;
                String storedPassword = userPrefs.getString(userKey + "_password", "");
                return password.equals(storedPassword);
            } else {
                // Nếu là username, tìm trong tất cả các tài khoản
                for (String key : userPrefs.getAll().keySet()) {
                    if (key.endsWith("_username")) {
                        String storedUsername = userPrefs.getString(key, "");
                        if (usernameOrEmail.equals(storedUsername)) {
                            // Tìm thấy username, kiểm tra password
                            String passwordKey = key.replace("_username", "_password");
                            String storedPassword = userPrefs.getString(passwordKey, "");
                            return password.equals(storedPassword);
                        }
                    }
                }
            }

            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean checkDemoAccount(String usernameOrEmail, String password) {
        // Tài khoản demo để test
        return (usernameOrEmail.equals("admin") || usernameOrEmail.equals("admin@example.com")) &&
               password.equals("123456") ||
               (usernameOrEmail.equals("user") || usernameOrEmail.equals("user@example.com")) &&
               password.equals("123456");
    }

    private boolean isEmail(String input) {
        return Patterns.EMAIL_ADDRESS.matcher(input).matches();
    }

    private void saveLoginState(String usernameOrEmail) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("userIdentifier", usernameOrEmail);
        editor.putLong("loginTime", System.currentTimeMillis());

        // Lưu thêm thông tin để phân biệt email/username
        if (isEmail(usernameOrEmail)) {
            editor.putString("userEmail", usernameOrEmail);
        } else {
            editor.putString("username", usernameOrEmail);
            // Tìm email tương ứng nếu cần
            String email = findEmailByUsername(usernameOrEmail);
            if (!email.isEmpty()) {
                editor.putString("userEmail", email);
            }
        }

        editor.apply();
    }

    private String findEmailByUsername(String username) {
        try {
            if (database != null) {
                Cursor cursor = database.rawQuery(
                    "SELECT Email FROM User WHERE UserID = ? OR TenDangNhap = ?",
                    new String[]{username, username}
                );
                if (cursor.moveToFirst()) {
                    String email = cursor.getString(0);
                    cursor.close();
                    return email;
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private boolean isLoggedIn() {
        boolean loggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        long loginTime = sharedPreferences.getLong("loginTime", 0);
        long currentTime = System.currentTimeMillis();

        // Token hết hạn sau 30 ngày
        long tokenExpiry = 30 * 24 * 60 * 60 * 1000L; // 30 days in milliseconds

        if (loggedIn && (currentTime - loginTime) < tokenExpiry) {
            return true;
        } else if (loggedIn) {
            // Token hết hạn, xóa thông tin đăng nhập
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();
        }

        return false;
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
        // Gọi super.onBackPressed() trước khi thực hiện logic tùy chỉnh
        super.onBackPressed();
        // Đóng toàn bộ app khi back từ màn hình login
        finishAffinity();
    }
}
