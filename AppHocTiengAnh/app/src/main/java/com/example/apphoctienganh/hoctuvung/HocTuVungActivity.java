package com.example.apphoctienganh.hoctuvung;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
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

public class HocTuVungActivity extends AppCompatActivity {
    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    ImageView imgback;
    ArrayList<BoHocTap> boTuVungs;
    BoHocTapAdapter adapter;
    ListView botuvungs;
    int idbo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hoctuvung);

        try {
            // Set title
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("📚 Học từ vựng");
            } else {
                setTitle("📚 Học từ vựng");
            }

            initViews();
            setupClickListeners();
            AddArrayBTV();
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
            botuvungs = findViewById(R.id.listviewHTV);
            imgback = findViewById(R.id.imgVBackHTV);
            boTuVungs = new ArrayList<>();

            // Thêm nút trang chủ
            ImageView btnHome = findViewById(R.id.btnHome);
            if (btnHome != null) {
                btnHome.setOnClickListener(v -> {
                    Intent intent = new Intent(HocTuVungActivity.this, MainActivity.class);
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

    private void AddArrayBTV() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);

            if (database == null) {
                Toast.makeText(this, "Không thể kết nối database", Toast.LENGTH_SHORT).show();
                addDefaultVocabularyData();
                return;
            }

            // Kiểm tra bảng có tồn tại không
            Cursor tableCheck = database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='BoTuVung'", null);

            if (!tableCheck.moveToFirst()) {
                // Bảng không tồn tại, tạo dữ liệu mặc định
                tableCheck.close();
                Toast.makeText(this, "Tạo dữ liệu từ vựng mặc định", Toast.LENGTH_SHORT).show();
                addDefaultVocabularyData();
                return;
            }
            tableCheck.close();

            Cursor cursor = database.rawQuery("SELECT * FROM BoTuVung", null);
            boTuVungs.clear();

            if (cursor.moveToFirst()) {
                do {
                    try {
                        int idIndex = cursor.getColumnIndex("IDBo");
                        int tenIndex = cursor.getColumnIndex("TenBo");

                        if (idIndex >= 0 && tenIndex >= 0) {
                            int id = cursor.getInt(idIndex);
                            String ten = cursor.getString(tenIndex);

                            if (ten != null && !ten.trim().isEmpty()) {
                                boTuVungs.add(new BoHocTap(id, id, ten));
                            }
                        }
                    } catch (Exception e) {
                        // Bỏ qua record lỗi và tiếp tục
                        continue;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();

            if (boTuVungs.isEmpty()) {
                Toast.makeText(this, "Database trống, tạo dữ liệu mặc định", Toast.LENGTH_SHORT).show();
                addDefaultVocabularyData();
            } else {
                Toast.makeText(this, "Đã tải " + boTuVungs.size() + " bộ từ vựng", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Thêm dữ liệu mặc định khi có lỗi
            addDefaultVocabularyData();
        }
    }

    private void addDefaultVocabularyData() {
        boTuVungs.clear();
        boTuVungs.add(new BoHocTap(1, 1, "Từ vựng cơ bản - Gia đình"));
        boTuVungs.add(new BoHocTap(2, 2, "Từ vựng cơ bản - Màu sắc"));
        boTuVungs.add(new BoHocTap(3, 3, "Từ vựng cơ bản - Động vật"));
        boTuVungs.add(new BoHocTap(4, 4, "Từ vựng nâng cao - Công việc"));
        boTuVungs.add(new BoHocTap(5, 5, "Từ vựng nâng cao - Du lịch"));
        boTuVungs.add(new BoHocTap(6, 6, "Từ vựng giao tiếp - Chào hỏi"));
        boTuVungs.add(new BoHocTap(7, 7, "Từ vựng giao tiếp - Mua sắm"));
        boTuVungs.add(new BoHocTap(8, 8, "Từ vựng giao tiếp - Thể thao"));
    }

    private void setupAdapter() {
        try {
            adapter = new BoHocTapAdapter(this, R.layout.row_botuvung, boTuVungs);
            botuvungs.setAdapter(adapter);

            botuvungs.setOnItemClickListener((parent, view, position, id) -> {
                try {
                    BoHocTap selectedBo = boTuVungs.get(position);
                    idbo = selectedBo.getIdBo();

                    // Chuyển đến Activity danh sách từ vựng
                    Intent intent = new Intent(HocTuVungActivity.this, DSTuVungActivity.class);
                    intent.putExtra("idbo", idbo);
                    intent.putExtra("tenbo", selectedBo.getTenBo());
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(HocTuVungActivity.this, "Lỗi khi mở danh sách từ vựng", Toast.LENGTH_SHORT).show();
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
