package com.example.apphoctienganh.luyennghe;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LuyenNgheActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setTitle("Luyện nghe");

            // Tạo layout đơn giản bằng code
            android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
            layout.setOrientation(android.widget.LinearLayout.VERTICAL);
            layout.setPadding(32, 32, 32, 32);

            android.widget.TextView message = new android.widget.TextView(this);
            message.setText("Chức năng luyện nghe đang được phát triển...");
            message.setTextSize(16);
            layout.addView(message);

            setContentView(layout);

            Toast.makeText(this, "LuyenNgheActivity loaded", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
