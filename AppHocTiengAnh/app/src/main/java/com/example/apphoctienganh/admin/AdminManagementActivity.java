package com.example.apphoctienganh.admin;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminManagementActivity extends AppCompatActivity {

    private SharedPreferences adminPrefs;
    private LinearLayout adminListLayout;
    private EditText edtUsername, edtPassword, edtFullName, edtEmail;
    private TextView tvStatus;
    private String editingAdminId = null; // null = thêm mới, có giá trị = đang sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("👥 Quản lý Admin");

        // Kiểm tra quyền admin
        AdminAuthManager authManager = AdminAuthManager.getInstance(this);
        if (!authManager.isAdminLoggedIn()) {
            Toast.makeText(this, "❌ Cần đăng nhập Admin để truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        adminPrefs = getSharedPreferences("AdminAccounts", MODE_PRIVATE);

        // Tạo admin mặc định nếu chưa có
        createDefaultAdminIfNeeded();

        createLayout();
        loadAdminList();
    }

    private void createDefaultAdminIfNeeded() {
        // Kiểm tra xem đã có admin mặc định chưa
        if (!adminPrefs.contains("admin_admin_username")) {
            SharedPreferences.Editor editor = adminPrefs.edit();
            editor.putString("admin_admin_username", "admin");
            editor.putString("admin_admin_password", "admin123");
            editor.putString("admin_admin_fullname", "Administrator");
            editor.putString("admin_admin_email", "admin@sunnysky.com");
            editor.putString("admin_admin_role", "Super Admin");
            editor.putLong("admin_admin_created", System.currentTimeMillis());
            editor.apply();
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
        headerText.setText("👥 QUẢN LÝ ADMIN");
        headerText.setTextSize(20);
        headerText.setTextColor(0xFF1976D2);
        headerText.setTypeface(null, android.graphics.Typeface.BOLD);
        headerText.setGravity(android.view.Gravity.CENTER);
        headerText.setPadding(0, 0, 0, 20);
        mainLayout.addView(headerText);

        // Form thêm/sửa admin
        createAdminForm(mainLayout);

        // Danh sách admin
        createAdminListSection(mainLayout);

        scrollView.addView(mainLayout);
        setContentView(scrollView);
    }

    private void createAdminForm(LinearLayout parent) {
        CardView formCard = createCard();
        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(16, 16, 16, 16);

        TextView formTitle = new TextView(this);
        formTitle.setText("➕ Thêm/Sửa Admin");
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

        // Username
        TextView lblUsername = new TextView(this);
        lblUsername.setText("👤 Tên đăng nhập:");
        lblUsername.setTextColor(0xFF333333);
        lblUsername.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblUsername);

        edtUsername = new EditText(this);
        edtUsername.setHint("Nhập tên đăng nhập admin");
        edtUsername.setPadding(12, 12, 12, 12);
        edtUsername.setBackgroundColor(0xFFF8F8F8);
        edtUsername.setLayoutParams(params);
        formLayout.addView(edtUsername);

        // Password
        TextView lblPassword = new TextView(this);
        lblPassword.setText("🔐 Mật khẩu:");
        lblPassword.setTextColor(0xFF333333);
        lblPassword.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblPassword);

        edtPassword = new EditText(this);
        edtPassword.setHint("Nhập mật khẩu");
        edtPassword.setPadding(12, 12, 12, 12);
        edtPassword.setBackgroundColor(0xFFF8F8F8);
        edtPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        edtPassword.setLayoutParams(params);
        formLayout.addView(edtPassword);

        // Full Name
        TextView lblFullName = new TextView(this);
        lblFullName.setText("📋 Họ và tên:");
        lblFullName.setTextColor(0xFF333333);
        lblFullName.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblFullName);

        edtFullName = new EditText(this);
        edtFullName.setHint("Nhập họ và tên đầy đủ");
        edtFullName.setPadding(12, 12, 12, 12);
        edtFullName.setBackgroundColor(0xFFF8F8F8);
        edtFullName.setLayoutParams(params);
        formLayout.addView(edtFullName);

        // Email
        TextView lblEmail = new TextView(this);
        lblEmail.setText("📧 Email:");
        lblEmail.setTextColor(0xFF333333);
        lblEmail.setTypeface(null, android.graphics.Typeface.BOLD);
        formLayout.addView(lblEmail);

        edtEmail = new EditText(this);
        edtEmail.setHint("Nhập địa chỉ email");
        edtEmail.setPadding(12, 12, 12, 12);
        edtEmail.setBackgroundColor(0xFFF8F8F8);
        edtEmail.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        edtEmail.setLayoutParams(params);
        formLayout.addView(edtEmail);

        // Buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        Button btnSave = createButton("💾 Lưu", 0xFF4CAF50);
        btnSave.setOnClickListener(v -> saveAdmin());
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

    private void createAdminListSection(LinearLayout parent) {
        CardView listCard = createCard();
        LinearLayout listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(16, 16, 16, 16);

        TextView listTitle = new TextView(this);
        listTitle.setText("📋 Danh sách Admin");
        listTitle.setTextSize(16);
        listTitle.setTextColor(0xFF1976D2);
        listTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        listTitle.setPadding(0, 0, 0, 12);
        listLayout.addView(listTitle);

        adminListLayout = new LinearLayout(this);
        adminListLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.addView(adminListLayout);

        Button btnRefresh = createButton("🔄 Làm mới danh sách", 0xFF2196F3);
        btnRefresh.setOnClickListener(v -> loadAdminList());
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

    private void loadAdminList() {
        try {
            adminListLayout.removeAllViews();

            Map<String, ?> allPrefs = adminPrefs.getAll();
            List<AdminInfo> adminList = new ArrayList<>();

            // Thu thập thông tin admin từ SharedPreferences
            for (String key : allPrefs.keySet()) {
                if (key.endsWith("_username")) {
                    String adminId = key.substring(6, key.length() - 9); // Bỏ "admin_" và "_username"
                    String username = adminPrefs.getString(key, "");
                    String password = adminPrefs.getString("admin_" + adminId + "_password", "");
                    String fullname = adminPrefs.getString("admin_" + adminId + "_fullname", "");
                    String email = adminPrefs.getString("admin_" + adminId + "_email", "");
                    String role = adminPrefs.getString("admin_" + adminId + "_role", "Admin");
                    long created = adminPrefs.getLong("admin_" + adminId + "_created", 0);

                    adminList.add(new AdminInfo(adminId, username, password, fullname, email, role, created));
                }
            }

            if (adminList.isEmpty()) {
                TextView emptyText = new TextView(this);
                emptyText.setText("📭 Chưa có admin nào trong hệ thống!");
                emptyText.setTextColor(0xFF757575);
                emptyText.setGravity(android.view.Gravity.CENTER);
                emptyText.setPadding(16, 32, 16, 32);
                adminListLayout.addView(emptyText);
            } else {
                for (AdminInfo admin : adminList) {
                    createAdminItem(admin);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách admin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void createAdminItem(AdminInfo admin) {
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

        // Admin info
        TextView adminInfo = new TextView(this);
        adminInfo.setText("👤 " + admin.username + " (" + admin.fullname + ")");
        adminInfo.setTextSize(14);
        adminInfo.setTextColor(0xFF333333);
        adminInfo.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(adminInfo);

        TextView emailInfo = new TextView(this);
        emailInfo.setText("📧 " + admin.email + " | 🛡️ " + admin.role);
        emailInfo.setTextSize(12);
        emailInfo.setTextColor(0xFF666666);
        emailInfo.setPadding(0, 4, 0, 8);
        itemLayout.addView(emailInfo);

        // Action buttons
        LinearLayout actionLayout = new LinearLayout(this);
        actionLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = createSmallButton("✏️ Sửa", 0xFF2196F3);
        btnEdit.setOnClickListener(v -> editAdmin(admin));
        actionLayout.addView(btnEdit);

        // Không cho phép xóa admin mặc định
        if (!admin.adminId.equals("admin")) {
            Button btnDelete = createSmallButton("🗑️ Xóa", 0xFFE53935);
            btnDelete.setOnClickListener(v -> confirmDeleteAdmin(admin));
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            deleteParams.setMargins(8, 0, 0, 0);
            btnDelete.setLayoutParams(deleteParams);
            actionLayout.addView(btnDelete);
        }

        itemLayout.addView(actionLayout);
        itemCard.addView(itemLayout);
        adminListLayout.addView(itemCard);
    }

    private void saveAdmin() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String fullname = edtFullName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password) ||
            TextUtils.isEmpty(fullname) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "❌ Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "❌ Mật khẩu phải có ít nhất 6 ký tự!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SharedPreferences.Editor editor = adminPrefs.edit();

            if (editingAdminId == null) {
                // Thêm mới - kiểm tra trùng username
                if (adminPrefs.contains("admin_" + username + "_username")) {
                    Toast.makeText(this, "❌ Tên đăng nhập đã tồn tại!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Tạo admin mới
                String adminId = username;
                editor.putString("admin_" + adminId + "_username", username);
                editor.putString("admin_" + adminId + "_password", password);
                editor.putString("admin_" + adminId + "_fullname", fullname);
                editor.putString("admin_" + adminId + "_email", email);
                editor.putString("admin_" + adminId + "_role", "Admin");
                editor.putLong("admin_" + adminId + "_created", System.currentTimeMillis());

                Toast.makeText(this, "✅ Đã thêm admin thành công!", Toast.LENGTH_SHORT).show();
            } else {
                // Cập nhật admin hiện có
                editor.putString("admin_" + editingAdminId + "_password", password);
                editor.putString("admin_" + editingAdminId + "_fullname", fullname);
                editor.putString("admin_" + editingAdminId + "_email", email);

                Toast.makeText(this, "✅ Đã cập nhật admin thành công!", Toast.LENGTH_SHORT).show();
            }

            editor.apply();
            clearForm();
            loadAdminList();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi lưu admin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void editAdmin(AdminInfo admin) {
        editingAdminId = admin.adminId;
        edtUsername.setText(admin.username);
        edtUsername.setEnabled(false); // Không cho sửa username
        edtPassword.setText(admin.password);
        edtFullName.setText(admin.fullname);
        edtEmail.setText(admin.email);

        tvStatus.setText("✏️ Chế độ: Đang sửa admin \"" + admin.username + "\"");
        tvStatus.setTextColor(0xFFFF9800);

        Toast.makeText(this, "📝 Đang sửa admin: " + admin.username, Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteAdmin(AdminInfo admin) {
        new AlertDialog.Builder(this)
            .setTitle("🗑️ Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa admin \"" + admin.username + "\"?\n\n" +
                       "Thao tác này không thể hoàn tác!")
            .setPositiveButton("Xóa", (dialog, which) -> deleteAdmin(admin))
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void deleteAdmin(AdminInfo admin) {
        try {
            SharedPreferences.Editor editor = adminPrefs.edit();
            editor.remove("admin_" + admin.adminId + "_username");
            editor.remove("admin_" + admin.adminId + "_password");
            editor.remove("admin_" + admin.adminId + "_fullname");
            editor.remove("admin_" + admin.adminId + "_email");
            editor.remove("admin_" + admin.adminId + "_role");
            editor.remove("admin_" + admin.adminId + "_created");
            editor.apply();

            Toast.makeText(this, "✅ Đã xóa admin \"" + admin.username + "\"", Toast.LENGTH_SHORT).show();
            loadAdminList();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi xóa admin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editingAdminId = null;
        edtUsername.setText("");
        edtUsername.setEnabled(true);
        edtPassword.setText("");
        edtFullName.setText("");
        edtEmail.setText("");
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

    // Class để lưu thông tin admin
    private static class AdminInfo {
        String adminId;
        String username;
        String password;
        String fullname;
        String email;
        String role;
        long created;

        AdminInfo(String adminId, String username, String password, String fullname, String email, String role, long created) {
            this.adminId = adminId;
            this.username = username;
            this.password = password;
            this.fullname = fullname;
            this.email = email;
            this.role = role;
            this.created = created;
        }
    }
}
