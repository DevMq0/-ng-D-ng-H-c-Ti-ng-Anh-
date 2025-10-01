package com.example.apphoctienganh.tracnghiem;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.R;
import com.example.apphoctienganh.bohoctap.BoHocTap;
import com.example.apphoctienganh.bohoctap.BoHocTapAdapter;
import com.example.apphoctienganh.database.Database;
import com.example.apphoctienganh.utils.HomeButtonHelper;

import java.util.ArrayList;

public class TracNghiemActivity extends AppCompatActivity {
    ListView listView;
    ArrayList<BoHocTap> boHocTapArrayList;
    BoHocTapAdapter boHocTapAdapter;
    ImageView imgback;
    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    int idbocauhoi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trac_nghiem);

        try {
            // Set title
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("🎯 Trắc nghiệm");
            } else {
                setTitle("🎯 Trắc nghiệm");
            }

            initViews();
            setupClickListeners();
            AddArrayBoCauHoi();
            setupAdapter();

            // Thêm nút quay về trang chủ sử dụng utility
            HomeButtonHelper.addHomeButton(this, null);

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khởi tạo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            listView = findViewById(R.id.listViewTracNghiem);
            imgback = findViewById(R.id.menuTracNghiem);
            boHocTapArrayList = new ArrayList<>();
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khởi tạo views: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        // Thiết lập nút back gốc sử dụng utility
        HomeButtonHelper.setupBackButton(this, imgback);
    }

    private void AddArrayBoCauHoi() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            Cursor cursor = database.rawQuery("SELECT * FROM BoCauHoi", null);
            boHocTapArrayList.clear();

            if (cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndex("IDBo");
                    int tenIndex = cursor.getColumnIndex("TenBo");
                    int hinhIndex = cursor.getColumnIndex("Hinh");

                    if (idIndex >= 0 && tenIndex >= 0) {
                        int id = cursor.getInt(idIndex);
                        String ten = cursor.getString(tenIndex);
                        // Sử dụng constructor đúng: (idBo, stt, tenBo)
                        boHocTapArrayList.add(new BoHocTap(id, id, ten)); // Dùng id làm cả idBo và stt
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();

            if (boHocTapArrayList.isEmpty()) {
                // Thêm dữ liệu mặc định nếu database trống
                addDefaultQuizData();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            // Thêm dữ liệu mặc định khi có lỗi
            addDefaultQuizData();
        }
    }

    private void addDefaultQuizData() {
        boHocTapArrayList.add(new BoHocTap(1, 1, "Trắc nghiệm cơ bản"));
        boHocTapArrayList.add(new BoHocTap(2, 2, "Trắc nghiệm nâng cao"));
        boHocTapArrayList.add(new BoHocTap(3, 3, "Kiểm tra tổng hợp"));
    }

    private void setupAdapter() {
        try {
            boHocTapAdapter = new BoHocTapAdapter(this, R.layout.layout_item_bht, boHocTapArrayList);
            listView.setAdapter(boHocTapAdapter);

            listView.setOnItemClickListener((parent, view, position, id) -> {
                try {
                    BoHocTap selectedBo = boHocTapArrayList.get(position);
                    idbocauhoi = selectedBo.getIdBo();

                    // Chuyển đến Activity làm bài trắc nghiệm
                    Intent intent = new Intent(TracNghiemActivity.this, QuizActivity.class);
                    intent.putExtra("idbocauhoi", idbocauhoi);
                    intent.putExtra("tenbo", selectedBo.getTenBo());
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(TracNghiemActivity.this, "Lỗi khi mở bài trắc nghiệm", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi thiết lập adapter: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
