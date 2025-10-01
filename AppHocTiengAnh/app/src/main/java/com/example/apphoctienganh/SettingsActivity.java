package com.example.apphoctienganh;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchNotifications, switchSound, switchAutoSave;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Thiết lập action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Cài đặt");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        loadSettings();
        setupClickListeners();
    }

    private void initViews() {
        // Khởi tạo SharedPreferences
        sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE);

        // Tìm các view trong layout (nếu layout tồn tại)
        try {
            switchNotifications = findViewById(R.id.switch_notifications);
            switchSound = findViewById(R.id.switch_sound);
            switchAutoSave = findViewById(R.id.switch_auto_save);
        } catch (Exception e) {
            // Nếu không tìm thấy layout, hiển thị thông báo
            Toast.makeText(this, "Giao diện cài đặt đang được phát triển", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSettings() {
        // Load cài đặt đã lưu
        if (switchNotifications != null) {
            switchNotifications.setChecked(sharedPreferences.getBoolean("notifications", true));
        }
        if (switchSound != null) {
            switchSound.setChecked(sharedPreferences.getBoolean("sound", true));
        }
        if (switchAutoSave != null) {
            switchAutoSave.setChecked(sharedPreferences.getBoolean("auto_save", true));
        }
    }

    private void setupClickListeners() {
        if (switchNotifications != null) {
            switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveSettingAndShowToast("notifications", isChecked, "Thông báo");
            });
        }

        if (switchSound != null) {
            switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveSettingAndShowToast("sound", isChecked, "Âm thanh");
            });
        }

        if (switchAutoSave != null) {
            switchAutoSave.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveSettingAndShowToast("auto_save", isChecked, "Tự động lưu");
            });
        }
    }

    private void saveSettingAndShowToast(String key, boolean value, String settingName) {
        // Lưu cài đặt
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, value);
        editor.apply();

        // Hiển thị thông báo
        String status = value ? "bật" : "tắt";
        Toast.makeText(this, settingName + " đã " + status, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
