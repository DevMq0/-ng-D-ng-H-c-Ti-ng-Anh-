package com.example.apphoctienganh.database;

import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Database {
    private static final String TAG = "Database";
    
    public static SQLiteDatabase initDatabase(Activity activity, String databaseName) {
        try {
            String outFileName = activity.getApplicationInfo().dataDir + "/databases/" + databaseName;
            File f = new File(outFileName);
            
            Log.d(TAG, "Checking database file: " + outFileName);
            
            if (!f.exists()) {
                Log.d(TAG, "Database file not found, copying from assets...");
                
                try {
                    InputStream inputStream = activity.getAssets().open(databaseName);
                    
                    File folder = new File(activity.getApplicationInfo().dataDir + "/databases/");
                    if (!folder.exists()) {
                        boolean created = folder.mkdirs();
                        Log.d(TAG, "Database folder created: " + created);
                    }
                    
                    FileOutputStream myOutput = new FileOutputStream(outFileName);
                    byte[] buffer = new byte[1024];

                    int length;
                    while ((length = inputStream.read(buffer)) > 0) {
                        myOutput.write(buffer, 0, length);
                    }

                    myOutput.flush();
                    myOutput.close();
                    inputStream.close();

                    Log.d(TAG, "Database copied successfully from assets");

                } catch (IOException e) {
                    Log.e(TAG, "Error copying database from assets: " + e.getMessage(), e);
                    // Nếu không copy được, tạo database trống và các bảng cơ bản
                    return createEmptyDatabaseWithTables(activity, databaseName);
                }
            } else {
                Log.d(TAG, "Database file already exists");
            }

            // Mở database
            SQLiteDatabase database = activity.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null);

            if (database != null) {
                Log.d(TAG, "Database opened successfully");
                // Đảm bảo các bảng cần thiết tồn tại
                createTablesIfNeeded(database);

                // Luôn kiểm tra và bổ sung dữ liệu từ vựng nếu thiếu
                ensureVocabularyDataExists(database);
            } else {
                Log.e(TAG, "Failed to open database");
            }

            return database;

        } catch (Exception e) {
            Log.e(TAG, "Error initializing database: " + e.getMessage(), e);
            // Fallback: tạo database trống với dữ liệu mẫu
            return createEmptyDatabaseWithTables(activity, databaseName);
        }
    }

    private static SQLiteDatabase createEmptyDatabaseWithTables(Activity activity, String databaseName) {
        try {
            Log.d(TAG, "Creating empty database with basic tables...");
            SQLiteDatabase database = activity.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null);

            if (database != null) {
                createTablesIfNeeded(database);
                addSampleDataIfEmpty(database);
                Log.d(TAG, "Empty database created successfully");
            }

            return database;
        } catch (Exception e) {
            Log.e(TAG, "Error creating empty database: " + e.getMessage(), e);
            return null;
        }
    }

    private static void addSampleDataIfEmpty(SQLiteDatabase database) {
        try {
            // Kiểm tra và thêm dữ liệu mẫu cho bảng BoTuVung
            if (isDatabaseEmpty(database, "BoTuVung")) {
                Log.d(TAG, "Adding sample data to BoTuVung table");

                String[] sampleVocab = {
                    "Từ vựng cơ bản - Gia đình",
                    "Từ vựng cơ bản - Màu sắc",
                    "Từ vựng cơ bản - Động vật",
                    "Từ vựng nâng cao - Công việc",
                    "Từ vựng nâng cao - Du lịch",
                    "Từ vựng giao tiếp - Chào hỏi",
                    "Từ vựng giao tiếp - Mua sắm",
                    "Từ vựng giao tiếp - Thể thao"
                };

                for (int i = 0; i < sampleVocab.length; i++) {
                    database.execSQL("INSERT INTO BoTuVung (IDBo, TenBo, Hinh) VALUES (?, ?, ?)",
                        new Object[]{i + 1, sampleVocab[i], ""});
                }
            }

            // Kiểm tra và thêm dữ liệu từ vựng chi tiết
            if (isDatabaseEmpty(database, "TuVung")) {
                Log.d(TAG, "Adding detailed vocabulary data to TuVung table");
                addDetailedVocabularyData(database);
            }

            // Kiểm tra và thêm dữ liệu mẫu cho bảng BoDienKhuyet
            if (isDatabaseEmpty(database, "BoDienKhuyet")) {
                Log.d(TAG, "Adding sample data to BoDienKhuyet table");

                String[] sampleFillBlanks = {
                    "Điền khuyết cơ bản - Ngữ pháp",
                    "Điền khuyết cơ bản - Thì động từ",
                    "Điền khuyết cơ bản - Từ loại",
                    "Điền khuyết nâng cao - Cấu trúc câu",
                    "Điền khuyết nâng cao - Từ vựng",
                    "Điền khuyết tổng hợp - Reading",
                    "Điền khuyết tổng hợp - Listening",
                    "Điền khuyết tổng hợp - Mixed"
                };

                for (int i = 0; i < sampleFillBlanks.length; i++) {
                    database.execSQL("INSERT INTO BoDienKhuyet (IDBo, TenBo, Hinh) VALUES (?, ?, ?)",
                        new Object[]{i + 1, sampleFillBlanks[i], ""});
                }
            }

            Log.d(TAG, "Sample data added successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error adding sample data: " + e.getMessage(), e);
        }
    }

    private static void addDetailedVocabularyData(SQLiteDatabase database) {
        try {
            Log.d(TAG, "Adding comprehensive vocabulary data...");

            // Bộ 1: Từ vựng cơ bản - Gia đình
            String[][] familyVocab = {
                {"Father", "Cha, bố", "noun"},
                {"Mother", "Mẹ", "noun"},
                {"Brother", "Anh trai, em trai", "noun"},
                {"Sister", "Chị gái, em gái", "noun"},
                {"Son", "Con trai", "noun"},
                {"Daughter", "Con gái", "noun"},
                {"Grandfather", "Ông", "noun"},
                {"Grandmother", "Bà", "noun"},
                {"Uncle", "Chú, bác, cậu", "noun"},
                {"Aunt", "Cô, dì, thím", "noun"},
                {"Cousin", "Anh chị em họ", "noun"},
                {"Husband", "Chồng", "noun"},
                {"Wife", "Vợ", "noun"},
                {"Parents", "Cha mẹ", "noun"},
                {"Children", "Những đứa con", "noun"}
            };
            insertVocabularyBatch(database, 1, familyVocab);

            // Bộ 2: Từ vựng cơ bản - Màu sắc
            String[][] colorVocab = {
                {"Red", "Màu đỏ", "adjective"},
                {"Blue", "Màu xanh dương", "adjective"},
                {"Green", "Màu xanh lá", "adjective"},
                {"Yellow", "Màu vàng", "adjective"},
                {"White", "Màu trắng", "adjective"},
                {"Black", "Màu đen", "adjective"},
                {"Orange", "Màu cam", "adjective"},
                {"Purple", "Màu tím", "adjective"},
                {"Pink", "Màu hồng", "adjective"},
                {"Brown", "Màu nâu", "adjective"},
                {"Gray", "Màu xám", "adjective"},
                {"Silver", "Màu bạc", "adjective"},
                {"Gold", "Màu vàng kim", "adjective"},
                {"Colorful", "Đầy màu sắc", "adjective"},
                {"Bright", "Sáng, tươi", "adjective"}
            };
            insertVocabularyBatch(database, 2, colorVocab);

            // Bộ 3: Từ vựng cơ bản - Động vật
            String[][] animalVocab = {
                {"Cat", "Con mèo", "noun"},
                {"Dog", "Con chó", "noun"},
                {"Bird", "Con chim", "noun"},
                {"Fish", "Con cá", "noun"},
                {"Elephant", "Con voi", "noun"},
                {"Lion", "Sư tử", "noun"},
                {"Tiger", "Hổ", "noun"},
                {"Bear", "Gấu", "noun"},
                {"Rabbit", "Thỏ", "noun"},
                {"Horse", "Ngựa", "noun"},
                {"Cow", "Bò", "noun"},
                {"Pig", "Heo", "noun"},
                {"Chicken", "Gà", "noun"},
                {"Duck", "Vịt", "noun"},
                {"Snake", "Rắn", "noun"}
            };
            insertVocabularyBatch(database, 3, animalVocab);

            // Bộ 4: Từ vựng nâng cao - Công việc
            String[][] jobVocab = {
                {"Teacher", "Giáo viên", "noun"},
                {"Doctor", "Bác sĩ", "noun"},
                {"Engineer", "Kỹ sư", "noun"},
                {"Student", "Học sinh, sinh viên", "noun"},
                {"Worker", "Công nhân", "noun"},
                {"Manager", "Quản lý", "noun"},
                {"Director", "Giám đốc", "noun"},
                {"Nurse", "Y tá", "noun"},
                {"Lawyer", "Luật sư", "noun"},
                {"Accountant", "Kế toán", "noun"},
                {"Programmer", "Lập trình viên", "noun"},
                {"Designer", "Nhà thiết kế", "noun"},
                {"Journalist", "Nhà báo", "noun"},
                {"Chef", "Đầu bếp", "noun"},
                {"Artist", "Nghệ sĩ", "noun"},
                {"Scientist", "Nhà khoa học", "noun"},
                {"Police officer", "Cảnh sát", "noun"},
                {"Firefighter", "Lính cứu hỏa", "noun"},
                {"Pilot", "Phi công", "noun"},
                {"Architect", "Kiến trúc sư", "noun"}
            };
            insertVocabularyBatch(database, 4, jobVocab);

            // Bộ 5: Từ vựng nâng cao - Du lịch
            String[][] travelVocab = {
                {"Airport", "Sân bay", "noun"},
                {"Hotel", "Khách sạn", "noun"},
                {"Restaurant", "Nhà hàng", "noun"},
                {"Passport", "Hộ chiếu", "noun"},
                {"Ticket", "Vé", "noun"},
                {"Luggage", "Hành lý", "noun"},
                {"Suitcase", "Va li", "noun"},
                {"Check-in", "Làm thủ tục", "verb"},
                {"Check-out", "Trả phòng", "verb"},
                {"Reservation", "Đặt chỗ", "noun"},
                {"Tourist", "Khách du lịch", "noun"},
                {"Guide", "Hướng dẫn viên", "noun"},
                {"Map", "Bản đồ", "noun"},
                {"Destination", "Điểm đến", "noun"},
                {"Journey", "Cuộc hành trình", "noun"},
                {"Adventure", "Cuộc phiêu lưu", "noun"},
                {"Beach", "Bãi biển", "noun"},
                {"Mountain", "Núi", "noun"},
                {"Museum", "Bảo tàng", "noun"},
                {"Temple", "Chùa, đền", "noun"},
                {"Souvenir", "Quà lưu niệm", "noun"},
                {"Currency", "Tiền tệ", "noun"},
                {"Exchange rate", "Tỷ giá", "noun"},
                {"Taxi", "Taxi", "noun"},
                {"Bus", "Xe buýt", "noun"}
            };
            insertVocabularyBatch(database, 5, travelVocab);

            // Bộ 6: Từ vựng giao tiếp - Chào hỏi
            String[][] greetingVocab = {
                {"Hello", "Xin chào", "greeting"},
                {"Hi", "Chào", "greeting"},
                {"Good morning", "Chào buổi sáng", "greeting"},
                {"Good afternoon", "Chào buổi chiều", "greeting"},
                {"Good evening", "Chào buổi tối", "greeting"},
                {"Good night", "Chúc ngủ ngon", "greeting"},
                {"Goodbye", "Tạm biệt", "greeting"},
                {"See you later", "Hẹn gặp lại", "phrase"},
                {"Nice to meet you", "Rất vui được gặp bạn", "phrase"},
                {"How are you?", "Bạn khỏe không?", "question"},
                {"I'm fine", "Tôi khỏe", "response"},
                {"Thank you", "Cảm ơn", "phrase"},
                {"You're welcome", "Không có gì", "response"},
                {"Excuse me", "Xin lỗi (để qua)", "phrase"},
                {"Sorry", "Xin lỗi", "phrase"},
                {"Please", "Xin vui lòng", "phrase"},
                {"What's your name?", "Tên bạn là gì?", "question"},
                {"My name is...", "Tên tôi là...", "response"},
                {"Where are you from?", "Bạn đến từ đâu?", "question"},
                {"I'm from...", "Tôi đến từ...", "response"}
            };
            insertVocabularyBatch(database, 6, greetingVocab);

            // Bộ 7: Từ vựng giao tiếp - Mua sắm
            String[][] shoppingVocab = {
                {"Shop", "Cửa hàng", "noun"},
                {"Store", "Cửa hàng", "noun"},
                {"Market", "Chợ", "noun"},
                {"Shopping mall", "Trung tâm mua sắm", "noun"},
                {"Buy", "Mua", "verb"},
                {"Sell", "Bán", "verb"},
                {"Price", "Giá", "noun"},
                {"Cost", "Chi phí", "noun"},
                {"Money", "Tiền", "noun"},
                {"Cash", "Tiền mặt", "noun"},
                {"Credit card", "Thẻ tín dụng", "noun"},
                {"Receipt", "Hóa đơn", "noun"},
                {"Discount", "Giảm giá", "noun"},
                {"Sale", "Khuyến mãi", "noun"},
                {"Customer", "Khách hàng", "noun"},
                {"Shopkeeper", "Người bán hàng", "noun"},
                {"How much?", "Bao nhiêu tiền?", "question"},
                {"Too expensive", "Quá đắt", "phrase"},
                {"Cheap", "Rẻ", "adjective"},
                {"Expensive", "Đắt", "adjective"},
                {"Size", "Kích thước", "noun"},
                {"Color", "Màu sắc", "noun"},
                {"Quality", "Chất lượng", "noun"},
                {"Bargain", "Mặc cả", "verb"},
                {"Payment", "Thanh toán", "noun"}
            };
            insertVocabularyBatch(database, 7, shoppingVocab);

            // Bộ 8: Từ vựng giao tiếp - Thể thao
            String[][] sportsVocab = {
                {"Football", "Bóng đá", "noun"},
                {"Basketball", "Bóng rổ", "noun"},
                {"Tennis", "Quần vợt", "noun"},
                {"Swimming", "Bơi lội", "noun"},
                {"Running", "Chạy bộ", "noun"},
                {"Cycling", "Đạp xe", "noun"},
                {"Volleyball", "Bóng chuyền", "noun"},
                {"Badminton", "Cầu lông", "noun"},
                {"Table tennis", "Bóng bàn", "noun"},
                {"Golf", "Golf", "noun"},
                {"Baseball", "Bóng chày", "noun"},
                {"Hockey", "Khúc côn cầu", "noun"},
                {"Boxing", "Đấm bốc", "noun"},
                {"Yoga", "Yoga", "noun"},
                {"Gym", "Phòng tập", "noun"},
                {"Coach", "Huấn luyện viên", "noun"},
                {"Player", "Người chơi", "noun"},
                {"Team", "Đội", "noun"},
                {"Match", "Trận đấu", "noun"},
                {"Score", "Tỷ số", "noun"}
            };
            insertVocabularyBatch(database, 8, sportsVocab);

            Log.d(TAG, "All detailed vocabulary data added successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error adding detailed vocabulary data: " + e.getMessage(), e);
        }
    }

    private static void insertVocabularyBatch(SQLiteDatabase database, int idBo, String[][] vocabData) {
        try {
            for (String[] vocab : vocabData) {
                database.execSQL("INSERT INTO TuVung (IDBo, DapAn, DichNghia, LoaiTu, Audio, Anh) VALUES (?, ?, ?, ?, ?, ?)",
                    new Object[]{idBo, vocab[0], vocab[1], vocab[2], "", null});
            }
            Log.d(TAG, "Added " + vocabData.length + " vocabulary items for category " + idBo);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting vocabulary batch for category " + idBo + ": " + e.getMessage(), e);
        }
    }

    private static void createTablesIfNeeded(SQLiteDatabase database) {
        try {
            // Tạo bảng BoTuVung nếu chưa có
            database.execSQL("CREATE TABLE IF NOT EXISTS BoTuVung (" +
                    "IDBo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenBo TEXT NOT NULL, " +
                    "Hinh TEXT" +
                    ");");

            // Tạo bảng TuVung nếu chưa có
            database.execSQL("CREATE TABLE IF NOT EXISTS TuVung (" +
                    "IDTu INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "IDBo INTEGER, " +
                    "DapAn TEXT NOT NULL, " +
                    "DichNghia TEXT NOT NULL, " +
                    "LoaiTu TEXT, " +
                    "Audio TEXT, " +
                    "Anh BLOB, " +
                    "FOREIGN KEY(IDBo) REFERENCES BoTuVung(IDBo)" +
                    ");");

            // Tạo bảng BoDienKhuyet nếu chưa có
            database.execSQL("CREATE TABLE IF NOT EXISTS BoDienKhuyet (" +
                    "IDBo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenBo TEXT NOT NULL, " +
                    "Hinh TEXT" +
                    ");");

            // Tạo bảng CauDienKhuyet nếu chưa có
            database.execSQL("CREATE TABLE IF NOT EXISTS CauDienKhuyet (" +
                    "IDCau INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "IDBo INTEGER, " +
                    "CauHoi TEXT NOT NULL, " +
                    "DapAn TEXT NOT NULL, " +
                    "GiaiThich TEXT, " +
                    "DichNghia TEXT, " +
                    "FOREIGN KEY(IDBo) REFERENCES BoDienKhuyet(IDBo)" +
                    ");");

            // Tạo bảng BoLuyenNghe nếu chưa có
            database.execSQL("CREATE TABLE IF NOT EXISTS BoLuyenNghe (" +
                    "IDBo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "TenBo TEXT NOT NULL, " +
                    "MoTa TEXT, " +
                    "MucDo INTEGER DEFAULT 1" +
                    ");");

            // Tạo bảng CauLuyenNghe nếu chưa có
            database.execSQL("CREATE TABLE IF NOT EXISTS CauLuyenNghe (" +
                    "IDCau INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "IDBo INTEGER, " +
                    "HuongDan TEXT NOT NULL, " +
                    "NoiDungAmThanh TEXT NOT NULL, " +
                    "CauHoi TEXT NOT NULL, " +
                    "DapAnA TEXT NOT NULL, " +
                    "DapAnB TEXT NOT NULL, " +
                    "DapAnC TEXT NOT NULL, " +
                    "DapAnD TEXT NOT NULL, " +
                    "DapAnDung INTEGER NOT NULL, " +
                    "GiaiThich TEXT, " +
                    "FOREIGN KEY(IDBo) REFERENCES BoLuyenNghe(IDBo)" +
                    ");");

            // Tạo bảng User nếu chưa có
            database.execSQL("CREATE TABLE IF NOT EXISTS User (" +
                    "UserID TEXT PRIMARY KEY, " +
                    "TenDangNhap TEXT, " +
                    "MatKhau TEXT, " +
                    "Email TEXT, " +
                    "HoTen TEXT, " +
                    "SDT TEXT" +
                    ");");

            Log.d(TAG, "All tables created/verified successfully including listening tables");

        } catch (Exception e) {
            Log.e(TAG, "Error creating tables: " + e.getMessage(), e);
        }
    }

    public static boolean isDatabaseEmpty(SQLiteDatabase database, String tableName) {
        try {
            android.database.Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + tableName, null);
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();
            return count == 0;
        } catch (Exception e) {
            Log.e(TAG, "Error checking if table is empty: " + e.getMessage(), e);
            return true; // Assume empty if error
        }
    }

    private static void ensureVocabularyDataExists(SQLiteDatabase database) {
        try {
            // Kiểm tra và thêm dữ liệu mẫu cho bảng BoTuVung
            if (isDatabaseEmpty(database, "BoTuVung")) {
                Log.d(TAG, "Adding sample data to BoTuVung table");

                String[] sampleVocab = {
                    "Từ vựng cơ bản - Gia đình",
                    "Từ vựng cơ bản - Màu sắc",
                    "Từ vựng cơ bản - Động vật",
                    "Từ vựng nâng cao - Công việc",
                    "Từ vựng nâng cao - Du lịch",
                    "Từ vựng giao tiếp - Chào hỏi",
                    "Từ vựng giao tiếp - Mua sắm",
                    "Từ vựng giao tiếp - Thể thao"
                };

                for (int i = 0; i < sampleVocab.length; i++) {
                    database.execSQL("INSERT INTO BoTuVung (IDBo, TenBo, Hinh) VALUES (?, ?, ?)",
                        new Object[]{i + 1, sampleVocab[i], ""});
                }
            }

            // Kiểm tra và thêm dữ liệu từ vựng chi tiết
            if (isDatabaseEmpty(database, "TuVung")) {
                Log.d(TAG, "Adding detailed vocabulary data to TuVung table");
                addDetailedVocabularyData(database);
            }

            // Kiểm tra và thêm dữ liệu mẫu cho bảng BoDienKhuyet
            if (isDatabaseEmpty(database, "BoDienKhuyet")) {
                Log.d(TAG, "Adding sample data to BoDienKhuyet table");

                String[] sampleFillBlanks = {
                    "Điền khuyết cơ bản - Ngữ pháp",
                    "Điền khuyết cơ bản - Thì động từ",
                    "Điền khuyết cơ bản - Từ loại",
                    "Điền khuyết nâng cao - Cấu trúc câu",
                    "Điền khuyết nâng cao - Từ vựng",
                    "Điền khuyết tổng hợp - Reading",
                    "Điền khuyết tổng hợp - Listening",
                    "Điền khuyết tổng hợp - Mixed"
                };

                for (int i = 0; i < sampleFillBlanks.length; i++) {
                    database.execSQL("INSERT INTO BoDienKhuyet (IDBo, TenBo, Hinh) VALUES (?, ?, ?)",
                        new Object[]{i + 1, sampleFillBlanks[i], ""});
                }
            }

            // Kiểm tra và thêm dữ liệu câu hỏi điền khuyết
            if (isDatabaseEmpty(database, "CauDienKhuyet")) {
                Log.d(TAG, "Adding fill-in-the-blank questions to CauDienKhuyet table");
                addFillBlanksQuestions(database);
            }

            Log.d(TAG, "Sample data ensured successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error ensuring vocabulary data: " + e.getMessage(), e);
        }
    }

    private static void addFillBlanksQuestions(SQLiteDatabase database) {
        try {
            Log.d(TAG, "Adding comprehensive fill-in-the-blank questions...");

            // Bộ 1: Điền khuyết cơ bản - Ngữ pháp
            String[][] grammarQuestions = {
                {"I ___ a student.", "am", "Sử dụng 'am' với chủ ngữ 'I'", "Tôi là một học sinh."},
                {"She ___ very beautiful.", "is", "Sử dụng 'is' với chủ ngữ số ít", "Cô ấy rất đẹp."},
                {"They ___ my friends.", "are", "Sử dụng 'are' với chủ ngữ số nhiều", "Họ là bạn của tôi."},
                {"This ___ my book.", "is", "Sử dụng 'is' với 'this'", "Đây là cuốn sách của tôi."},
                {"We ___ happy.", "are", "Sử dụng 'are' với chủ ngữ 'we'", "Chúng tôi vui vẻ."},
                {"He ___ a doctor.", "is", "Sử dụng 'is' với chủ ngữ số ít", "Anh ấy là bác sĩ."},
                {"You ___ very kind.", "are", "Sử dụng 'are' với chủ ngữ 'you'", "Bạn rất tốt bụng."},
                {"It ___ a cat.", "is", "Sử dụng 'is' với chủ ngữ 'it'", "Nó là một con mèo."}
            };
            insertFillBlanksQuestionBatch(database, 1, grammarQuestions);

            // Bộ 2: Điền khuyết cơ bản - Thì động từ
            String[][] tenseQuestions = {
                {"I ___ to school every day.", "go", "Thì hiện tại đơn với chủ ngữ 'I'", "Tôi đi học mỗi ngày."},
                {"She ___ English yesterday.", "studied", "Thì quá khứ đơn", "Cô ấy đã học tiếng Anh hôm qua."},
                {"They ___ playing football now.", "are", "Thì hiện tại tiếp diễn", "Họ đang chơi bóng đá."},
                {"We ___ dinner at 7 PM.", "have", "Thì hiện tại đơn với 'we'", "Chúng tôi ăn tối lúc 7 giờ."},
                {"He ___ his homework last night.", "did", "Thì quá khứ đơn", "Anh ấy đã làm bài tập tối qua."},
                {"I ___ watching TV right now.", "am", "Thì hiện tại tiếp diễn với 'I'", "Tôi đang xem TV."},
                {"You ___ very well yesterday.", "played", "Thì quá khứ đơn", "Bạn đã chơi rất hay hôm qua."},
                {"She ___ to music every evening.", "listens", "Thì hiện tại đơn với ngôi thứ 3 số ít", "Cô ấy nghe nhạc mỗi tối."}
            };
            insertFillBlanksQuestionBatch(database, 2, tenseQuestions);

            // Bộ 3: Điền khuyết cơ bản - Từ loại
            String[][] wordTypeQuestions = {
                {"This is a ___ book.", "good", "Tính từ bổ nghĩa cho danh từ", "Đây là một cuốn sách hay."},
                {"She runs very ___.", "fast", "Trạng từ bổ nghĩa cho động từ", "Cô ấy chạy rất nhanh."},
                {"I ___ apples.", "like", "Động từ biểu thị sở thích", "Tôi thích táo."},
                {"The ___ is shining.", "sun", "Danh từ chỉ thiên thể", "Mặt trời đang chiếu sáng."},
                {"He speaks ___ English.", "fluent", "Tính từ bổ nghĩa", "Anh ấy nói tiếng Anh lưu loát."},
                {"They ___ hard every day.", "work", "Động từ chỉ hành động", "Họ làm việc chăm chỉ mỗi ngày."},
                {"My ___ is red.", "car", "Danh từ chỉ phương tiện", "Xe của tôi màu đỏ."},
                {"She is very ___.", "smart", "Tính từ mô tả tính cách", "Cô ấy rất thông minh."}
            };
            insertFillBlanksQuestionBatch(database, 3, wordTypeQuestions);

            // Bộ 4: Điền khuyết nâng cao - Cấu trúc câu
            String[][] structureQuestions = {
                {"Not only is he smart, ___ he is also kind.", "but", "Cấu trúc 'not only...but also'", "Anh ấy không chỉ thông minh mà còn tốt bụng."},
                {"If I ___ rich, I would help the poor.", "were", "Câu điều kiện loại 2", "Nếu tôi giàu, tôi sẽ giúp người nghèo."},
                {"She is ___ intelligent that she can solve any problem.", "so", "Cấu trúc 'so...that'", "Cô ấy thông minh đến nỗi có thể giải quyết mọi vấn đề."},
                {"___ studying hard, he failed the exam.", "Despite", "Cấu trúc 'despite + Ving'", "Mặc dù học chăm chỉ, anh ấy vẫn trượt kỳ thi."},
                {"The book ___ I bought yesterday is very interesting.", "that", "Mệnh đề quan hệ", "Cuốn sách mà tôi mua hôm qua rất hay."},
                {"I wish I ___ speak English fluently.", "could", "Cấu trúc 'wish + could'", "Tôi ước tôi có thể nói tiếng Anh lưu loát."},
                {"___ hard he tries, he cannot succeed.", "However", "Cấu trúc 'however + adj'", "Dù anh ấy cố gắng thế nào, anh ấy không thể thành công."},
                {"She asked me ___ I was doing.", "what", "Câu hỏi gián tiếp", "Cô ấy hỏi tôi đang làm gì."}
            };
            insertFillBlanksQuestionBatch(database, 4, structureQuestions);

            // Bộ 5: Điền khuyết nâng cao - Từ vựng
            String[][] advancedVocabQuestions = {
                {"The company decided to ___ its operations to Asia.", "expand", "Động từ 'mở rộng'", "Công ty quyết định mở rộng hoạt động sang châu Á."},
                {"His ___ in mathematics helped him solve the problem.", "expertise", "Danh từ 'chuyên môn'", "Chuyên môn toán học giúp anh ấy giải quyết vấn đề."},
                {"The new technology will ___ traditional methods.", "replace", "Động từ 'thay thế'", "Công nghệ mới sẽ thay thế phương pháp truyền thống."},
                {"She has a ___ understanding of the subject.", "comprehensive", "Tính từ 'toàn diện'", "Cô ấy có hiểu biết toàn diện về chủ đề này."},
                {"The project requires ___ planning.", "meticulous", "Tính từ 'tỉ mỉ'", "Dự án yêu cầu kế hoạch tỉ mỉ."},
                {"His ___ to detail is remarkable.", "attention", "Danh từ trong cụm từ 'attention to detail'", "Sự chú ý đến chi tiết của anh ấy thật đáng chú ý."},
                {"The evidence was ___ and convincing.", "compelling", "Tính từ 'thuyết phục'", "Bằng chứng rất thuyết phục và có sức thuyết phục."},
                {"She ___ her success to hard work.", "attributes", "Động từ 'quy cho'", "Cô ấy quy thành công cho sự chăm chỉ."}
            };
            insertFillBlanksQuestionBatch(database, 5, advancedVocabQuestions);

            // Bộ 6: Điền khuyết tổng hợp - Reading
            String[][] readingQuestions = {
                {"The novel ___ by the famous author was well-received.", "written", "Quá khứ phân từ", "Cuốn tiểu thuyết được viết bởi tác giả nổi tiếng được đón nhận tốt."},
                {"___ the weather was bad, we decided to go hiking.", "Although", "Liên từ chỉ sự tương phản", "Mặc dù thời tiết xấu, chúng tôi quyết định đi bộ đường dài."},
                {"The research ___ that exercise improves mental health.", "indicates", "Động từ 'chỉ ra'", "Nghiên cứu chỉ ra rằng tập thể dục cải thiện sức khỏe tâm thần."},
                {"Students are ___ to submit their assignments on time.", "required", "Bị động với 'required'", "Học sinh được yêu cầu nộp bài tập đúng hạn."},
                {"The museum ___ a collection of ancient artifacts.", "houses", "Động từ 'chứa'", "Bảo tàng chứa một bộ sưu tập các hiện vật cổ."},
                {"___ technology advances, our lives become easier.", "As", "Liên từ chỉ thời gian", "Khi công nghệ tiến bộ, cuộc sống của chúng ta trở nên dễ dàng hơn."},
                {"The ___ of the building was completed last year.", "construction", "Danh từ 'xây dựng'", "Việc xây dựng tòa nhà đã hoàn thành năm ngoái."},
                {"Her ___ performance earned her a promotion.", "outstanding", "Tính từ 'xuất sắc'", "Hiệu suất xuất sắc của cô ấy đã giúp cô ấy được thăng chức."}
            };
            insertFillBlanksQuestionBatch(database, 6, readingQuestions);

            // Bộ 7: Điền khuyết tổng hợp - Listening
            String[][] listeningQuestions = {
                {"Can you ___ me where the library is?", "tell", "Động từ trong câu hỏi đường", "Bạn có thể chỉ cho tôi thư viện ở đâu không?"},
                {"I'm ___ to hear from you soon.", "looking", "Cụm động từ 'looking forward to'", "Tôi mong sớm nhận được tin của bạn."},
                {"The meeting has been ___ until next week.", "postponed", "Động từ 'hoãn lại'", "Cuộc họp đã được hoãn đến tuần sau."},
                {"Could you please ___ the volume down?", "turn", "Cụm động từ 'turn down'", "Bạn có thể vặn nhỏ âm lượng được không?"},
                {"I ___ to call you yesterday, but I forgot.", "meant", "Động từ 'có ý định'", "Tôi có ý định gọi cho bạn hôm qua, nhưng tôi đã quên."},
                {"The train ___ at platform 3 in five minutes.", "arrives", "Động từ chỉ lịch trình", "Tàu sẽ đến sân ga số 3 trong 5 phút nữa."},
                {"Please ___ your seat belt during the flight.", "fasten", "Động từ 'thắt'", "Vui lòng thắt dây an toàn trong suốt chuyến bay."},
                {"The weather forecast ___ rain tomorrow.", "predicts", "Động từ 'dự báo'", "Dự báo thời tiết có mưa ngày mai."}
            };
            insertFillBlanksQuestionBatch(database, 7, listeningQuestions);

            // Bộ 8: Điền khuyết tổng hợp - Mixed
            String[][] mixedQuestions = {
                {"The conference will ___ place next month.", "take", "Cụm động từ 'take place'", "Hội nghị sẽ diễn ra tháng sau."},
                {"She ___ her keys and couldn't get into the house.", "lost", "Động từ quá khứ 'mất'", "Cô ấy đã làm mất chìa khóa và không thể vào nhà."},
                {"The company is ___ for qualified candidates.", "searching", "Động từ tiếp diễn 'tìm kiếm'", "Công ty đang tìm kiếm những ứng viên có trình độ."},
                {"___ you mind if I open the window?", "Would", "Cấu trúc lịch sự 'Would you mind'", "Bạn có phiền nếu tôi mở cửa sổ không?"},
                {"The problem was ___ difficult to solve.", "too", "Cấu trúc 'too...to'", "Vấn đề quá khó để giải quyết."},
                {"I have been ___ English for five years.", "studying", "Thì hiện tại hoàn thành tiếp diễn", "Tôi đã học tiếng Anh được 5 năm."},
                {"The movie was ___ interesting that I watched it twice.", "so", "Cấu trúc 'so...that'", "Bộ phim hay đến nỗi tôi đã xem hai lần."},
                {"By the time he arrived, we ___ already left.", "had", "Thì quá khứ hoàn thành", "Đến khi anh ấy tới, chúng tôi đã đi rồi."}
            };
            insertFillBlanksQuestionBatch(database, 8, mixedQuestions);

            Log.d(TAG, "All fill-in-the-blank questions added successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error adding fill-in-the-blank questions: " + e.getMessage(), e);
        }
    }

    private static void insertFillBlanksQuestionBatch(SQLiteDatabase database, int idBo, String[][] questionData) {
        try {
            for (String[] question : questionData) {
                database.execSQL("INSERT INTO CauDienKhuyet (IDBo, CauHoi, DapAn, GiaiThich, DichNghia) VALUES (?, ?, ?, ?, ?)",
                    new Object[]{idBo, question[0], question[1], question[2], question[3]});
            }
            Log.d(TAG, "Added " + questionData.length + " fill-in-the-blank questions for category " + idBo);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting fill-in-the-blank questions for category " + idBo + ": " + e.getMessage(), e);
        }
    }
}
