package com.example.apphoctienganh.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.example.apphoctienganh.MainActivity;

public class HomeButtonHelper {

    /**
     * Thêm nút "Quay về trang chủ" vào Activity
     * @param activity Activity cần thêm nút
     * @param rootLayoutId ID của root layout (có thể null)
     */
    public static void addHomeButton(Activity activity, Integer rootLayoutId) {
        try {
            LinearLayout rootLayout = null;

            // Tìm root layout
            if (rootLayoutId != null) {
                rootLayout = activity.findViewById(rootLayoutId);
            }

            // Nếu không tìm thấy, tìm trong content view
            if (rootLayout == null) {
                android.view.View contentView = activity.findViewById(android.R.id.content);
                if (contentView instanceof ViewGroup) {
                    ViewGroup viewGroup = (ViewGroup) contentView;
                    if (viewGroup.getChildCount() > 0) {
                        android.view.View child = viewGroup.getChildAt(0);
                        if (child instanceof LinearLayout) {
                            rootLayout = (LinearLayout) child;
                        }
                    }
                }
            }

            if (rootLayout != null) {
                // Tạo nút quay về trang chủ
                Button homeButton = createHomeButton(activity);

                // Thêm nút vào cuối layout
                rootLayout.addView(homeButton);
            }
        } catch (Exception e) {
            // Nếu không thêm được nút, thông báo cho user
            Toast.makeText(activity, "Sử dụng nút back để về trang chủ", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Tạo nút "Quay về trang chủ" với thiết kế nhất quán
     * @param activity Activity chứa nút
     * @return Button đã được thiết kế
     */
    public static Button createHomeButton(Activity activity) {
        Button homeButton = new Button(activity);
        homeButton.setText("🏠 Quay về trang chủ");
        homeButton.setTextSize(16);
        homeButton.setTextColor(0xFFFFFFFF);
        homeButton.setBackgroundColor(0xFF2196F3);
        homeButton.setPadding(32, 16, 32, 16);
        homeButton.setAllCaps(false);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(32, 16, 32, 32);
        homeButton.setLayoutParams(params);

        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(activity, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.finish();
        });

        return homeButton;
    }

    /**
     * Thiết lập click listener cho nút back gốc
     * @param activity Activity hiện tại
     * @param backButton Nút back cần thiết lập
     */
    public static void setupBackButton(Activity activity, android.view.View backButton) {
        if (backButton != null) {
            backButton.setOnClickListener(v -> {
                Intent intent = new Intent(activity, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                activity.finish();
            });
        }
    }
}
