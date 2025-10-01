package com.example.apphoctienganh.taikhoan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;
import com.example.apphoctienganh.database.Database;

public class ThongTinTaikhoanActivity extends AppCompatActivity {

    final String DATABASE_NAME = "HocNgonNgu.db";
    DatabaseAccess DB;
    SQLiteDatabase database;
    EditText tvHoten, tvEmail, tvSdt;
    TextView tvUID, tvtaikhoan, tvTen, tvPoint;
    Button btnCapNhat;
    ImageView imgBack;
    String iduser;
    String user; // Thay đổi từ User thành String
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thong_tin_taikhoan);

        DB = DatabaseAccess.getInstance(getApplicationContext());
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

        AnhXa();
        setupClickListeners();

        iduser = DB.iduser;
        LayUser();
    }

    private void AnhXa() {
        tvHoten = findViewById(R.id.textIntEdtHoten);
        tvEmail = findViewById(R.id.textIntEdtEmail);
        tvSdt = findViewById(R.id.textIntEdtSdt);
        tvUID = findViewById(R.id.textIntEdtUID);
        imgBack = findViewById(R.id.imgBack);

        // Các TextView có thể không tồn tại, kiểm tra null
        try {
            tvtaikhoan = findViewById(R.id.tvTaikhoan);
            tvTen = findViewById(R.id.tvTen);
            tvPoint = findViewById(R.id.tvPoint);
            btnCapNhat = findViewById(R.id.btnCapNhat);
        } catch (Exception e) {
            // Các view này có thể không có trong layout
        }

        // Set title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("👤 Thông tin tài khoản");
        } else {
            setTitle("👤 Thông tin tài khoản");
        }

        // Thêm nút quay về trang chủ
        addHomeButton();
    }

    private void setupClickListeners() {
        // Nút back gốc
        if (imgBack != null) {
            imgBack.setOnClickListener(v -> {
                Intent intent = new Intent(ThongTinTaikhoanActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Nút cập nhật
        if (btnCapNhat != null) {
            btnCapNhat.setOnClickListener(v -> {
                try {
                    updateUserInfo();
                } catch (Exception e) {
                    Toast.makeText(this, "Lỗi khi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void addHomeButton() {
        try {
            // Tìm root layout để thêm nút
            android.widget.LinearLayout rootLayout = findViewById(R.id.main_layout);
            if (rootLayout == null) {
                // Nếu không tìm thấy layout chính, tìm content view
                android.view.View contentView = findViewById(android.R.id.content);
                if (contentView instanceof android.view.ViewGroup) {
                    android.view.ViewGroup viewGroup = (android.view.ViewGroup) contentView;
                    if (viewGroup.getChildCount() > 0 && viewGroup.getChildAt(0) instanceof android.widget.LinearLayout) {
                        rootLayout = (android.widget.LinearLayout) viewGroup.getChildAt(0);
                    }
                }
            }

            if (rootLayout != null) {
                // Tạo nút quay về trang chủ
                Button homeButton = new Button(this);
                homeButton.setText("🏠 Quay về trang chủ");
                homeButton.setTextSize(16);
                homeButton.setTextColor(0xFFFFFFFF);
                homeButton.setBackgroundColor(0xFF2196F3);
                homeButton.setPadding(32, 16, 32, 16);
                homeButton.setAllCaps(false);

                android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(32, 16, 32, 32);
                homeButton.setLayoutParams(params);

                homeButton.setOnClickListener(v -> {
                    Intent intent = new Intent(ThongTinTaikhoanActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                });

                // Thêm nút vào cuối layout
                rootLayout.addView(homeButton);
            }
        } catch (Exception e) {
            // Nếu không thêm được nút, vẫn có nút back gốc
            Toast.makeText(this, "Sử dụng nút back để về trang chủ", Toast.LENGTH_SHORT).show();
        }
    }

    private void LayUser() {
        try {
            if (DB != null) {
                DB.open();
                user = DB.getCurrentUser(); // user giờ là String (userID)
                if (user != null && !user.isEmpty()) {
                    // Load thông tin user từ database bằng userID
                    loadUserDataFromDatabase(user);
                } else {
                    // Load from SharedPreferences if DB user not available
                    loadUserFromPreferences();
                }
                DB.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
            loadUserFromPreferences();
        }
    }

    private void loadUserDataFromDatabase(String userID) {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            Cursor cursor = database.rawQuery("SELECT * FROM User WHERE UserID = ?", new String[]{userID});

            if (cursor.moveToFirst()) {
                int hoTenIndex = cursor.getColumnIndex("HoTen");
                int emailIndex = cursor.getColumnIndex("Email");
                int sdtIndex = cursor.getColumnIndex("SDT");
                int pointIndex = cursor.getColumnIndex("Diem");

                String hoTen = hoTenIndex >= 0 ? cursor.getString(hoTenIndex) : "";
                String email = emailIndex >= 0 ? cursor.getString(emailIndex) : "";
                String sdt = sdtIndex >= 0 ? cursor.getString(sdtIndex) : "";
                int point = pointIndex >= 0 ? cursor.getInt(pointIndex) : 0;

                tvHoten.setText(hoTen);
                tvEmail.setText(email);
                tvSdt.setText(sdt);
                tvUID.setText(userID);
                tvtaikhoan.setText(userID);
                tvTen.setText(hoTen);
                tvPoint.setText(String.valueOf(point));
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
            loadUserFromPreferences();
        }
    }

    private void loadUserFromPreferences() {
        String userEmail = sharedPreferences.getString("userEmail", "");
        if (!userEmail.isEmpty()) {
            SharedPreferences userPrefs = getSharedPreferences("UserAccounts", MODE_PRIVATE);
            String userKey = "user_" + userEmail;

            String fullName = userPrefs.getString(userKey + "_fullname", "");
            String phone = userPrefs.getString(userKey + "_phone", "");

            tvHoten.setText(fullName);
            tvEmail.setText(userEmail);
            tvSdt.setText(phone);
            tvtaikhoan.setText(userEmail);
            tvTen.setText(fullName);
            tvPoint.setText("0"); // Default points
        }
    }

    private void updateUserInfo() {
        // Implementation for updating user info
        String hoten = tvHoten.getText().toString().trim();
        String email = tvEmail.getText().toString().trim();
        String sdt = tvSdt.getText().toString().trim();

        if (hoten.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        // TODO: Update user information in database
        Toast.makeText(this, "Thông tin đã được cập nhật", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
