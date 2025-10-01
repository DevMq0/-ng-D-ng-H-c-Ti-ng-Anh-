package com.example.apphoctienganh.taikhoan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.R;
import com.example.apphoctienganh.database.Database;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText edtFullName, edtUsername, edtEmail, edtPhone, edtPassword, edtConfirmPassword;
    private MaterialButton btnSignup;
    private TextView txtLogin;
    private SharedPreferences sharedPreferences;
    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        sharedPreferences = getSharedPreferences("UserAccounts", MODE_PRIVATE);

        // Set title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("🆕 Đăng ký tài khoản");
        } else {
            setTitle("🆕 Đăng ký tài khoản");
        }

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        edtFullName = findViewById(R.id.edtFullName);
        edtUsername = findViewById(R.id.edtUsername);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnSignup = findViewById(R.id.btnSignup);
        txtLogin = findViewById(R.id.txtLogin);
    }

    private void setupClickListeners() {
        btnSignup.setOnClickListener(v -> performSignup());

        txtLogin.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void performSignup() {
        // Lấy dữ liệu từ các trường input
        String fullName = edtFullName.getText().toString().trim();
        String username = edtUsername.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();

        // Validate input
        if (!validateInput(fullName, username, email, phone, password, confirmPassword)) {
            return;
        }

        // Kiểm tra email và username đã tồn tại chưa
        if (isUserExists(email, username)) {
            Toast.makeText(this, "Email hoặc tên đăng nhập đã tồn tại!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Thực hiện đăng ký
        if (registerUser(fullName, username, email, phone, password)) {
            Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();

            // Chuyển về màn hình đăng nhập
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Đăng ký thất bại. Vui lòng thử lại!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInput(String fullName, String username, String email, String phone, String password, String confirmPassword) {
        // Kiểm tra các trường bắt buộc
        if (TextUtils.isEmpty(fullName)) {
            edtFullName.setError("Vui lòng nhập họ tên");
            edtFullName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(username)) {
            edtUsername.setError("Vui lòng nhập tên đăng nhập");
            edtUsername.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Vui lòng nhập email");
            edtEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            edtPassword.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            edtConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
            edtConfirmPassword.requestFocus();
            return false;
        }

        // Kiểm tra định dạng email (hỗ trợ tất cả ký tự @ đã được cho phép)
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ. Ví dụ: user@example.com");
            edtEmail.requestFocus();
            return false;
        }

        // Kiểm tra tên đăng nhập
        if (username.length() < 3) {
            edtUsername.setError("Tên đăng nhập phải có ít nhất 3 ký tự");
            edtUsername.requestFocus();
            return false;
        }

        // Kiểm tra mật khẩu
        if (password.length() < 6) {
            edtPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            edtPassword.requestFocus();
            return false;
        }

        // Kiểm tra xác nhận mật khẩu
        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            edtConfirmPassword.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isUserExists(String email, String username) {
        try {
            // Kiểm tra trong database
            database = Database.initDatabase(this, DATABASE_NAME);
            android.database.Cursor cursor = database.rawQuery(
                "SELECT * FROM User WHERE Email = ? OR UserID = ? OR TenDangNhap = ?",
                new String[]{email, username, username}
            );
            boolean exists = cursor.moveToFirst();
            cursor.close();

            if (exists) return true;

            // Kiểm tra trong SharedPreferences
            String userKey = "user_" + email;
            return sharedPreferences.contains(userKey + "_password");

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: chỉ kiểm tra SharedPreferences
            String userKey = "user_" + email;
            return sharedPreferences.contains(userKey + "_password");
        }
    }

    private boolean registerUser(String fullName, String username, String email, String phone, String password) {
        try {
            // Lưu vào database nếu có thể
            database = Database.initDatabase(this, DATABASE_NAME);
            String insertQuery = "INSERT INTO User (UserID, TenDangNhap, HoTen, Email, SDT, MatKhau, Diem) VALUES (?, ?, ?, ?, ?, ?, ?)";
            database.execSQL(insertQuery, new Object[]{username, username, fullName, email, phone, password, 0});

        } catch (Exception e) {
            e.printStackTrace();
            // Nếu database lỗi, chỉ lưu vào SharedPreferences
        }

        // Luôn lưu vào SharedPreferences để backup
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String userKey = "user_" + email;
            editor.putString(userKey + "_fullname", fullName);
            editor.putString(userKey + "_username", username);
            editor.putString(userKey + "_email", email);
            editor.putString(userKey + "_phone", phone);
            editor.putString(userKey + "_password", password);
            editor.putInt(userKey + "_score", 0);
            return editor.commit();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
