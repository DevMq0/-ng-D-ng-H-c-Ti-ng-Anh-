package com.example.apphoctienganh.sapxepcau;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SapXepCauActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setTitle("Sắp xếp câu");

            // Tạo layout đơn giản bằng code
            android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
            layout.setOrientation(android.widget.LinearLayout.VERTICAL);
            layout.setPadding(32, 32, 32, 32);

            android.widget.TextView message = new android.widget.TextView(this);
            message.setText("Chức năng sắp xếp câu đang được phát triển...");
            message.setTextSize(16);
            layout.addView(message);

            setContentView(layout);

            Toast.makeText(this, "SapXepCauActivity loaded", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
