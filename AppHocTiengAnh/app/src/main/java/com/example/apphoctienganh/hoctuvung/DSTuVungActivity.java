package com.example.apphoctienganh.hoctuvung;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.R;
import com.example.apphoctienganh.database.Database;

import java.util.ArrayList;

public class DSTuVungActivity extends AppCompatActivity {

    private static final String TAG = "DSTuVungActivity";
    private ListView listView;
    private TextView tvTitle;
    private ImageView imgBack, imgPractice;
    private ArrayList<TuVung> tuVungList;
    private DSTuVungAdapter adapter;

    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";
    private int idBo;
    private String tenBo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_danh_sach_tu_vung);

        try {
            // Nhận dữ liệu từ Intent
            Intent intent = getIntent();
            idBo = intent.getIntExtra("idbo", -1);
            tenBo = intent.getStringExtra("tenbo");

            if (idBo == -1 || tenBo == null) {
                Toast.makeText(this, "Lỗi: Không nhận được thông tin bộ từ vựng", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Set title
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(tenBo);
            } else {
                setTitle(tenBo);
            }

            initViews();
            setupClickListeners();
            loadVocabularyData();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: ", e);
            Toast.makeText(this, "Lỗi khởi tạo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            listView = findViewById(R.id.listViewTuVung);
            tvTitle = findViewById(R.id.tvTitleDSTV);
            imgBack = findViewById(R.id.imgBackDSTV);
            imgPractice = findViewById(R.id.imgPracticeDSTV);

            tuVungList = new ArrayList<>();

            // Set title cho TextView nếu có
            if (tvTitle != null && tenBo != null) {
                tvTitle.setText(tenBo);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in initViews: ", e);
            Toast.makeText(this, "Lỗi khởi tạo giao diện: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        // Nút quay lại
        if (imgBack != null) {
            imgBack.setOnClickListener(v -> finish());
        }

        // Nút luyện tập
        if (imgPractice != null) {
            imgPractice.setOnClickListener(v -> {
                if (!tuVungList.isEmpty()) {
                    Intent intent = new Intent(DSTuVungActivity.this, HocTuVungTestActivity.class);
                    intent.putExtra("idBo", idBo);
                    intent.putExtra("tenBo", tenBo);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Không có từ vựng để luyện tập", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadVocabularyData() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);

            if (database == null) {
                Toast.makeText(this, "Không thể kết nối database", Toast.LENGTH_SHORT).show();
                addDefaultVocabularyData();
                return;
            }

            // Kiểm tra bảng TuVung có tồn tại không
            Cursor tableCheck = database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='TuVung'", null);

            if (!tableCheck.moveToFirst()) {
                tableCheck.close();
                Toast.makeText(this, "Tạo dữ liệu từ vựng mặc định", Toast.LENGTH_SHORT).show();
                addDefaultVocabularyData();
                return;
            }
            tableCheck.close();

            // Truy vấn từ vựng theo idBo
            String query = "SELECT * FROM TuVung WHERE IDBo = ?";
            Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(idBo)});

            tuVungList.clear();

            if (cursor.moveToFirst()) {
                do {
                    try {
                        int idTuIndex = cursor.getColumnIndex("IDTu");
                        int idBoIndex = cursor.getColumnIndex("IDBo");
                        int dapAnIndex = cursor.getColumnIndex("DapAn");
                        int dichNghiaIndex = cursor.getColumnIndex("DichNghia");
                        int loaiTuIndex = cursor.getColumnIndex("LoaiTu");
                        int audioIndex = cursor.getColumnIndex("Audio");
                        int anhIndex = cursor.getColumnIndex("Anh");

                        if (idTuIndex >= 0 && idBoIndex >= 0 && dapAnIndex >= 0 && dichNghiaIndex >= 0) {
                            int idTu = cursor.getInt(idTuIndex);
                            int idBoValue = cursor.getInt(idBoIndex);
                            String dapAn = cursor.getString(dapAnIndex);
                            String dichNghia = cursor.getString(dichNghiaIndex);
                            String loaiTu = loaiTuIndex >= 0 ? cursor.getString(loaiTuIndex) : "";
                            String audio = audioIndex >= 0 ? cursor.getString(audioIndex) : "";
                            byte[] anh = anhIndex >= 0 ? cursor.getBlob(anhIndex) : null;

                            if (dapAn != null && !dapAn.trim().isEmpty() &&
                                dichNghia != null && !dichNghia.trim().isEmpty()) {
                                TuVung tuVung = new TuVung(idTu, idBoValue, dapAn, dichNghia, loaiTu, audio, anh);
                                tuVungList.add(tuVung);
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error processing vocabulary row: ", e);
                        continue;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();

            if (tuVungList.isEmpty()) {
                Toast.makeText(this, "Bộ từ vựng này chưa có dữ liệu", Toast.LENGTH_SHORT).show();
                addDefaultVocabularyData();
            } else {
                Toast.makeText(this, "Đã tải " + tuVungList.size() + " từ vựng", Toast.LENGTH_SHORT).show();
            }

            setupAdapter();

        } catch (Exception e) {
            Log.e(TAG, "Error loading vocabulary data: ", e);
            Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show();
            addDefaultVocabularyData();
        }
    }

    private void addDefaultVocabularyData() {
        tuVungList.clear();

        // Thêm dữ liệu mẫu dựa trên idBo với từ vựng phong phú hơn
        switch (idBo) {
            case 1: // Gia đình
                tuVungList.add(new TuVung(1, 1, "Father", "Cha, bố", "noun", "", null));
                tuVungList.add(new TuVung(2, 1, "Mother", "Mẹ", "noun", "", null));
                tuVungList.add(new TuVung(3, 1, "Brother", "Anh trai, em trai", "noun", "", null));
                tuVungList.add(new TuVung(4, 1, "Sister", "Chị gái, em gái", "noun", "", null));
                tuVungList.add(new TuVung(5, 1, "Son", "Con trai", "noun", "", null));
                tuVungList.add(new TuVung(6, 1, "Daughter", "Con gái", "noun", "", null));
                tuVungList.add(new TuVung(7, 1, "Grandfather", "Ông", "noun", "", null));
                tuVungList.add(new TuVung(8, 1, "Grandmother", "Bà", "noun", "", null));
                break;
            case 2: // Màu sắc
                tuVungList.add(new TuVung(6, 2, "Red", "Màu đỏ", "adjective", "", null));
                tuVungList.add(new TuVung(7, 2, "Blue", "Màu xanh dương", "adjective", "", null));
                tuVungList.add(new TuVung(8, 2, "Green", "Màu xanh lá", "adjective", "", null));
                tuVungList.add(new TuVung(9, 2, "Yellow", "Màu vàng", "adjective", "", null));
                tuVungList.add(new TuVung(10, 2, "White", "Màu trắng", "adjective", "", null));
                tuVungList.add(new TuVung(11, 2, "Black", "Màu đen", "adjective", "", null));
                tuVungList.add(new TuVung(12, 2, "Orange", "Màu cam", "adjective", "", null));
                tuVungList.add(new TuVung(13, 2, "Purple", "Màu tím", "adjective", "", null));
                break;
            case 3: // Động vật
                tuVungList.add(new TuVung(11, 3, "Cat", "Con mèo", "noun", "", null));
                tuVungList.add(new TuVung(12, 3, "Dog", "Con chó", "noun", "", null));
                tuVungList.add(new TuVung(13, 3, "Bird", "Con chim", "noun", "", null));
                tuVungList.add(new TuVung(14, 3, "Fish", "Con cá", "noun", "", null));
                tuVungList.add(new TuVung(15, 3, "Elephant", "Con voi", "noun", "", null));
                tuVungList.add(new TuVung(16, 3, "Lion", "Sư tử", "noun", "", null));
                tuVungList.add(new TuVung(17, 3, "Tiger", "Hổ", "noun", "", null));
                tuVungList.add(new TuVung(18, 3, "Bear", "Gấu", "noun", "", null));
                break;
            case 4: // Từ vựng nâng cao - Công việc
                tuVungList.add(new TuVung(16, 4, "Teacher", "Giáo viên", "noun", "", null));
                tuVungList.add(new TuVung(17, 4, "Doctor", "Bác sĩ", "noun", "", null));
                tuVungList.add(new TuVung(18, 4, "Engineer", "Kỹ sư", "noun", "", null));
                tuVungList.add(new TuVung(19, 4, "Student", "Học sinh, sinh viên", "noun", "", null));
                tuVungList.add(new TuVung(20, 4, "Worker", "Công nhân", "noun", "", null));
                tuVungList.add(new TuVung(21, 4, "Manager", "Quản lý", "noun", "", null));
                tuVungList.add(new TuVung(22, 4, "Director", "Giám đốc", "noun", "", null));
                tuVungList.add(new TuVung(23, 4, "Nurse", "Y tá", "noun", "", null));
                tuVungList.add(new TuVung(24, 4, "Lawyer", "Luật sư", "noun", "", null));
                tuVungList.add(new TuVung(25, 4, "Programmer", "Lập trình viên", "noun", "", null));
                break;
            case 5: // Từ vựng nâng cao - Du lịch
                tuVungList.add(new TuVung(26, 5, "Airport", "Sân bay", "noun", "", null));
                tuVungList.add(new TuVung(27, 5, "Hotel", "Khách sạn", "noun", "", null));
                tuVungList.add(new TuVung(28, 5, "Restaurant", "Nhà hàng", "noun", "", null));
                tuVungList.add(new TuVung(29, 5, "Passport", "Hộ chiếu", "noun", "", null));
                tuVungList.add(new TuVung(30, 5, "Ticket", "Vé", "noun", "", null));
                tuVungList.add(new TuVung(31, 5, "Luggage", "Hành lý", "noun", "", null));
                tuVungList.add(new TuVung(32, 5, "Tourist", "Khách du lịch", "noun", "", null));
                tuVungList.add(new TuVung(33, 5, "Guide", "Hướng dẫn viên", "noun", "", null));
                tuVungList.add(new TuVung(34, 5, "Beach", "Bãi biển", "noun", "", null));
                tuVungList.add(new TuVung(35, 5, "Mountain", "Núi", "noun", "", null));
                break;
            case 6: // Từ vựng giao tiếp - Chào hỏi
                tuVungList.add(new TuVung(36, 6, "Hello", "Xin chào", "greeting", "", null));
                tuVungList.add(new TuVung(37, 6, "Good morning", "Chào buổi sáng", "greeting", "", null));
                tuVungList.add(new TuVung(38, 6, "Good afternoon", "Chào buổi chiều", "greeting", "", null));
                tuVungList.add(new TuVung(39, 6, "Good evening", "Chào buổi tối", "greeting", "", null));
                tuVungList.add(new TuVung(40, 6, "Goodbye", "Tạm biệt", "greeting", "", null));
                tuVungList.add(new TuVung(41, 6, "Thank you", "Cảm ơn", "phrase", "", null));
                tuVungList.add(new TuVung(42, 6, "You're welcome", "Không có gì", "response", "", null));
                tuVungList.add(new TuVung(43, 6, "How are you?", "Bạn khỏe không?", "question", "", null));
                tuVungList.add(new TuVung(44, 6, "Nice to meet you", "Rất vui được gặp bạn", "phrase", "", null));
                tuVungList.add(new TuVung(45, 6, "What's your name?", "Tên bạn là gì?", "question", "", null));
                break;
            case 7: // Từ vựng giao tiếp - Mua sắm
                tuVungList.add(new TuVung(46, 7, "Shop", "Cửa hàng", "noun", "", null));
                tuVungList.add(new TuVung(47, 7, "Buy", "Mua", "verb", "", null));
                tuVungList.add(new TuVung(48, 7, "Sell", "Bán", "verb", "", null));
                tuVungList.add(new TuVung(49, 7, "Price", "Giá", "noun", "", null));
                tuVungList.add(new TuVung(50, 7, "Money", "Tiền", "noun", "", null));
                tuVungList.add(new TuVung(51, 7, "How much?", "Bao nhiêu tiền?", "question", "", null));
                tuVungList.add(new TuVung(52, 7, "Expensive", "Đắt", "adjective", "", null));
                tuVungList.add(new TuVung(53, 7, "Cheap", "Rẻ", "adjective", "", null));
                tuVungList.add(new TuVung(54, 7, "Customer", "Khách hàng", "noun", "", null));
                tuVungList.add(new TuVung(55, 7, "Receipt", "Hóa đơn", "noun", "", null));
                break;
            case 8: // Từ vựng giao tiếp - Thể thao
                tuVungList.add(new TuVung(56, 8, "Football", "Bóng đá", "noun", "", null));
                tuVungList.add(new TuVung(57, 8, "Basketball", "Bóng rổ", "noun", "", null));
                tuVungList.add(new TuVung(58, 8, "Tennis", "Quần vợt", "noun", "", null));
                tuVungList.add(new TuVung(59, 8, "Swimming", "Bơi lội", "noun", "", null));
                tuVungList.add(new TuVung(60, 8, "Running", "Chạy bộ", "noun", "", null));
                tuVungList.add(new TuVung(61, 8, "Player", "Người chơi", "noun", "", null));
                tuVungList.add(new TuVung(62, 8, "Team", "Đội", "noun", "", null));
                tuVungList.add(new TuVung(63, 8, "Match", "Trận đấu", "noun", "", null));
                tuVungList.add(new TuVung(64, 8, "Score", "Tỷ số", "noun", "", null));
                tuVungList.add(new TuVung(65, 8, "Coach", "Huấn luyện viên", "noun", "", null));
                break;
            default:
                tuVungList.add(new TuVung(1, idBo, "Hello", "Xin chào", "greeting", "", null));
                tuVungList.add(new TuVung(2, idBo, "Thank you", "Cảm ơn", "phrase", "", null));
                tuVungList.add(new TuVung(3, idBo, "Good morning", "Chào buổi sáng", "greeting", "", null));
                break;
        }

        setupAdapter();
        Toast.makeText(this, "Đã tạo " + tuVungList.size() + " từ vựng cho " + tenBo, Toast.LENGTH_SHORT).show();
    }

    private void setupAdapter() {
        try {
            if (adapter == null) {
                adapter = new DSTuVungAdapter(this, tuVungList);
                listView.setAdapter(adapter);
            } else {
                adapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up adapter: ", e);
            Toast.makeText(this, "Lỗi hiển thị danh sách: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
