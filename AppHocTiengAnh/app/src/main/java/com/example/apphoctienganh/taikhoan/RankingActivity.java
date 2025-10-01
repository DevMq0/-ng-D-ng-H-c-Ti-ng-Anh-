package com.example.apphoctienganh.taikhoan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;

public class RankingActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    AdapterRank adapterRank;
    TextView tvRank, tvTest;
    TextView tvPointrank1, tvPointrank2, tvPointrank3;
    ImageView imgback;
    Query database;
    ArrayList<UserRanking> list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        try {
            AnhXa();
            setupDatabase();
            addHomeButton(); // Thêm nút quay về trang chủ
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khởi tạo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupDatabase() {
        database = FirebaseDatabase.getInstance().getReference("User").orderByChild("point");
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        adapterRank = new AdapterRank(this, list);
        recyclerView.setAdapter(adapterRank);

        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull @NotNull DataSnapshot snapshot) {
                try {
                    list.clear();
                    for(DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        UserRanking userRanking = dataSnapshot.getValue(UserRanking.class);
                        if (userRanking != null) {
                            list.add(userRanking);
                        }
                    }
                    if (!list.isEmpty()) {
                        Collections.reverse(list);
                        adapterRank.notifyDataSetChanged();
                    } else {
                        Toast.makeText(RankingActivity.this,
                            "Chưa có dữ liệu xếp hạng",
                            Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(RankingActivity.this,
                        "Lỗi khi tải dữ liệu: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull @NotNull DatabaseError error) {
                Toast.makeText(RankingActivity.this,
                    "Lỗi kết nối: " + error.getMessage(),
                    Toast.LENGTH_SHORT).show();
            }
        });

        // Thiết lập nút back gốc
        if (imgback != null) {
            imgback.setOnClickListener(v -> {
                Intent intent = new Intent(RankingActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void addHomeButton() {
        try {
            // Tìm root layout để thêm nút
            View rootView = findViewById(android.R.id.content);
            if (rootView instanceof LinearLayout) {
                LinearLayout rootLayout = (LinearLayout) rootView;

                // Tạo nút quay về trang chủ
                Button homeButton = new Button(this);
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
                    Intent intent = new Intent(RankingActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                });

                // Thêm nút vào cuối layout
                rootLayout.addView(homeButton);
            }
        } catch (Exception e) {
            // Nếu không thêm được nút mới, vẫn có nút back gốc
            Toast.makeText(this, "Sử dụng nút back để về trang chủ", Toast.LENGTH_SHORT).show();
        }
    }

    private void AnhXa() {
        recyclerView = findViewById(R.id.recyclerViewRanking);
        imgback = findViewById(R.id.btnBack);

        // Set title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("🏆 Bảng xếp hạng");
        } else {
            setTitle("🏆 Bảng xếp hạng");
        }
    }
}
