package com.example.apphoctienganh.dienkhuyet;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;
import com.example.apphoctienganh.bohoctap.BoHocTap;
import com.example.apphoctienganh.bohoctap.BoHocTapAdapter;
import com.example.apphoctienganh.database.Database;
import com.example.apphoctienganh.utils.HomeButtonHelper;

import java.util.ArrayList;

public class DienKhuyetActivity extends AppCompatActivity {

    ListView listView;
    ImageView imgback;
    ArrayList<BoHocTap> boHocTapArrayList;
    BoHocTapAdapter boHocTapAdapter;
    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    int idbocauhoi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dien_khuyet);

        try {
            // Set title
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("📝 Điền khuyết");
            } else {
                setTitle("📝 Điền khuyết");
            }

            initViews();
            setupClickListeners();
            AddArrayBTN();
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
            listView = findViewById(R.id.lvdienkhuyet);
            imgback = findViewById(R.id.imgVBackDK);
            boHocTapArrayList = new ArrayList<>();

            // Thêm nút trang chủ
            ImageView btnHome = findViewById(R.id.btnHomeDK);
            if (btnHome != null) {
                btnHome.setOnClickListener(v -> {
                    Intent intent = new Intent(DienKhuyetActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                });
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khởi tạo views: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        // Thiết lập nút back gốc sử dụng utility
        HomeButtonHelper.setupBackButton(this, imgback);
    }

    private void AddArrayBTN() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);

            if (database == null) {
                Toast.makeText(this, "Không thể kết nối database", Toast.LENGTH_SHORT).show();
                addDefaultFillBlanksData();
                return;
            }

            // Kiểm tra bảng có tồn tại không
            Cursor tableCheck = database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='BoDienKhuyet'", null);

            if (!tableCheck.moveToFirst()) {
                // Bảng không tồn tại, tạo dữ liệu mặc định
                tableCheck.close();
                Toast.makeText(this, "Tạo dữ liệu điền khuyết mặc định", Toast.LENGTH_SHORT).show();
                addDefaultFillBlanksData();
                return;
            }
            tableCheck.close();

            Cursor cursor = database.rawQuery("SELECT * FROM BoDienKhuyet", null);
            boHocTapArrayList.clear();

            if (cursor.moveToFirst()) {
                do {
                    try {
                        int idIndex = cursor.getColumnIndex("IDBo");
                        int tenIndex = cursor.getColumnIndex("TenBo");

                        if (idIndex >= 0 && tenIndex >= 0) {
                            int id = cursor.getInt(idIndex);
                            String ten = cursor.getString(tenIndex);

                            if (ten != null && !ten.trim().isEmpty()) {
                                boHocTapArrayList.add(new BoHocTap(id, id, ten));
                            }
                        }
                    } catch (Exception e) {
                        // Bỏ qua record lỗi và tiếp tục
                        continue;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();

            if (boHocTapArrayList.isEmpty()) {
                Toast.makeText(this, "Database trống, tạo dữ liệu mặc định", Toast.LENGTH_SHORT).show();
                addDefaultFillBlanksData();
            } else {
                Toast.makeText(this, "Đã tải " + boHocTapArrayList.size() + " bộ điền khuyết", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Thêm dữ liệu mặc định khi có lỗi
            addDefaultFillBlanksData();
        }
    }

    private void addDefaultFillBlanksData() {
        boHocTapArrayList.clear();
        boHocTapArrayList.add(new BoHocTap(1, 1, "Điền khuyết cơ bản - Ngữ pháp"));
        boHocTapArrayList.add(new BoHocTap(2, 2, "Điền khuyết cơ bản - Thì động từ"));
        boHocTapArrayList.add(new BoHocTap(3, 3, "Điền khuyết cơ bản - Từ loại"));
        boHocTapArrayList.add(new BoHocTap(4, 4, "Điền khuyết nâng cao - Cấu trúc câu"));
        boHocTapArrayList.add(new BoHocTap(5, 5, "Điền khuyết nâng cao - Từ vựng"));
        boHocTapArrayList.add(new BoHocTap(6, 6, "Điền khuyết tổng hợp - Reading"));
        boHocTapArrayList.add(new BoHocTap(7, 7, "Điền khuyết tổng hợp - Listening"));
        boHocTapArrayList.add(new BoHocTap(8, 8, "Điền khuyết tổng hợp - Mixed"));
    }

    private void setupAdapter() {
        try {
            boHocTapAdapter = new BoHocTapAdapter(DienKhuyetActivity.this, R.layout.row_dienkhuyet, boHocTapArrayList);
            listView.setAdapter(boHocTapAdapter);
            boHocTapAdapter.notifyDataSetChanged();

            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    try {
                        BoHocTap selectedBo = boHocTapArrayList.get(position);
                        idbocauhoi = selectedBo.getIdBo();

                        // Chuyển đến Activity làm bài điền khuyết
                        Intent intent = new Intent(DienKhuyetActivity.this, FillBlanksTestActivity.class);
                        intent.putExtra("idbocauhoi", idbocauhoi);
                        intent.putExtra("tenbo", selectedBo.getTenBo());
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(DienKhuyetActivity.this, "Lỗi khi mở bài điền khuyết", Toast.LENGTH_SHORT).show();
                    }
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
