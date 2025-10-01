package com.example.apphoctienganh.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "english_learning.db";
    private static final int DATABASE_VERSION = 1;

    // Bảng listening_exercises
    public static final String TABLE_LISTENING_EXERCISES = "listening_exercises";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_INSTRUCTION = "instruction";
    public static final String COLUMN_AUDIO_TEXT = "audio_text";
    public static final String COLUMN_QUESTION = "question";
    public static final String COLUMN_OPTION_A = "option_a";
    public static final String COLUMN_OPTION_B = "option_b";
    public static final String COLUMN_OPTION_C = "option_c";
    public static final String COLUMN_OPTION_D = "option_d";
    public static final String COLUMN_CORRECT_ANSWER = "correct_answer";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_CREATED_AT = "created_at";

    // Bảng user_progress (để lưu tiến độ học tập)
    public static final String TABLE_USER_PROGRESS = "user_progress";
    public static final String COLUMN_EXERCISE_ID = "exercise_id";
    public static final String COLUMN_USER_ANSWER = "user_answer";
    public static final String COLUMN_IS_CORRECT = "is_correct";
    public static final String COLUMN_ATTEMPT_DATE = "attempt_date";
    public static final String COLUMN_TIME_SPENT = "time_spent";

    // Bảng learning_stats (thống kê học tập)
    public static final String TABLE_LEARNING_STATS = "learning_stats";
    public static final String COLUMN_STAT_DATE = "stat_date";
    public static final String COLUMN_TOTAL_EXERCISES = "total_exercises";
    public static final String COLUMN_CORRECT_ANSWERS = "correct_answers";
    public static final String COLUMN_LISTENING_SCORE = "listening_score";
    public static final String COLUMN_STUDY_TIME = "study_time";

    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng listening_exercises
        String createListeningExercisesTable = "CREATE TABLE " + TABLE_LISTENING_EXERCISES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_INSTRUCTION + " TEXT NOT NULL, " +
                COLUMN_AUDIO_TEXT + " TEXT NOT NULL, " +
                COLUMN_QUESTION + " TEXT NOT NULL, " +
                COLUMN_OPTION_A + " TEXT NOT NULL, " +
                COLUMN_OPTION_B + " TEXT NOT NULL, " +
                COLUMN_OPTION_C + " TEXT NOT NULL, " +
                COLUMN_OPTION_D + " TEXT NOT NULL, " +
                COLUMN_CORRECT_ANSWER + " INTEGER NOT NULL, " +
                COLUMN_DIFFICULTY + " TEXT DEFAULT 'BEGINNER', " +
                COLUMN_CATEGORY + " TEXT DEFAULT 'GENERAL', " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        // Tạo bảng user_progress
        String createUserProgressTable = "CREATE TABLE " + TABLE_USER_PROGRESS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EXERCISE_ID + " INTEGER NOT NULL, " +
                COLUMN_USER_ANSWER + " INTEGER NOT NULL, " +
                COLUMN_IS_CORRECT + " INTEGER NOT NULL, " +
                COLUMN_ATTEMPT_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COLUMN_TIME_SPENT + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY(" + COLUMN_EXERCISE_ID + ") REFERENCES " +
                TABLE_LISTENING_EXERCISES + "(" + COLUMN_ID + ")" +
                ")";

        // Tạo bảng learning_stats
        String createLearningStatsTable = "CREATE TABLE " + TABLE_LEARNING_STATS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_STAT_DATE + " DATE NOT NULL UNIQUE, " +
                COLUMN_TOTAL_EXERCISES + " INTEGER DEFAULT 0, " +
                COLUMN_CORRECT_ANSWERS + " INTEGER DEFAULT 0, " +
                COLUMN_LISTENING_SCORE + " REAL DEFAULT 0.0, " +
                COLUMN_STUDY_TIME + " INTEGER DEFAULT 0" +
                ")";

        db.execSQL(createListeningExercisesTable);
        db.execSQL(createUserProgressTable);
        db.execSQL(createLearningStatsTable);

        // Chèn dữ liệu mẫu
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LEARNING_STATS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LISTENING_EXERCISES);
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    private void insertSampleData(SQLiteDatabase db) {
        // Chèn dữ liệu mẫu cho bài tập luyện nghe
        String[] sampleExercises = {
            "INSERT INTO " + TABLE_LISTENING_EXERCISES + " (" +
                COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " +
                COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " +
                COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY +
                ") VALUES (" +
                "'Listen to the greeting:', " +
                "'Hello! How are you today?', " +
                "'What is the person saying?', " +
                "'Goodbye', " +
                "'Hello! How are you today?', " +
                "'Thank you', " +
                "'Sorry', " +
                "1, 'BEGINNER', 'GREETING')",

            "INSERT INTO " + TABLE_LISTENING_EXERCISES + " (" +
                COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " +
                COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " +
                COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY +
                ") VALUES (" +
                "'Listen to the introduction:', " +
                "'My name is John. I am a student.', " +
                "'What does John say about himself?', " +
                "'He is a teacher', " +
                "'He is a student', " +
                "'He is a doctor', " +
                "'He is a worker', " +
                "1, 'BEGINNER', 'INTRODUCTION')",

            "INSERT INTO " + TABLE_LISTENING_EXERCISES + " (" +
                COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " +
                COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " +
                COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY +
                ") VALUES (" +
                "'Listen to the time:', " +
                "'It is eight o''clock in the morning.', " +
                "'What time is it?', " +
                "'7:00 AM', " +
                "'8:00 AM', " +
                "'9:00 AM', " +
                "'8:00 PM', " +
                "1, 'BEGINNER', 'TIME')",

            "INSERT INTO " + TABLE_LISTENING_EXERCISES + " (" +
                COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " +
                COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " +
                COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY +
                ") VALUES (" +
                "'Listen to the weather:', " +
                "'Today is sunny and warm.', " +
                "'How is the weather?', " +
                "'Cold and rainy', " +
                "'Sunny and warm', " +
                "'Cloudy', " +
                "'Windy', " +
                "1, 'BEGINNER', 'WEATHER')",

            "INSERT INTO " + TABLE_LISTENING_EXERCISES + " (" +
                COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " +
                COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " +
                COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY +
                ") VALUES (" +
                "'Listen to the food order:', " +
                "'I would like a pizza and a coke, please.', " +
                "'What does the person want?', " +
                "'Burger and water', " +
                "'Pizza and coke', " +
                "'Sandwich and tea', " +
                "'Salad and juice', " +
                "1, 'BEGINNER', 'FOOD')",

            "INSERT INTO " + TABLE_LISTENING_EXERCISES + " (" +
                COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " +
                COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " +
                COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY +
                ") VALUES (" +
                "'Listen to the direction:', " +
                "'Turn left at the traffic light, then go straight.', " +
                "'What are the directions?', " +
                "'Turn right, then stop', " +
                "'Turn left, then go straight', " +
                "'Go back', " +
                "'Turn around', " +
                "1, 'BEGINNER', 'DIRECTION')"
        };

        for (String sql : sampleExercises) {
            db.execSQL(sql);
        }
    }
}
