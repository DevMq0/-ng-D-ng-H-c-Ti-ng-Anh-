package com.example.apphoctienganh.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ListeningExerciseDAO {

    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public ListeningExerciseDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }

    // Lấy tất cả bài tập luyện nghe
    public List<ListeningExercise> getAllExercises() {
        List<ListeningExercise> exercises = new ArrayList<>();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_LISTENING_EXERCISES +
                      " ORDER BY " + DatabaseHelper.COLUMN_ID;

        Cursor cursor = database.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                ListeningExercise exercise = cursorToExercise(cursor);
                exercises.add(exercise);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return exercises;
    }

    // Lấy bài tập theo độ khó
    public List<ListeningExercise> getExercisesByDifficulty(String difficulty) {
        List<ListeningExercise> exercises = new ArrayList<>();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_LISTENING_EXERCISES +
                      " WHERE " + DatabaseHelper.COLUMN_DIFFICULTY + " = ? ORDER BY " +
                      DatabaseHelper.COLUMN_ID;

        Cursor cursor = database.rawQuery(query, new String[]{difficulty});

        if (cursor.moveToFirst()) {
            do {
                ListeningExercise exercise = cursorToExercise(cursor);
                exercises.add(exercise);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return exercises;
    }

    // Lấy bài tập theo danh mục
    public List<ListeningExercise> getExercisesByCategory(String category) {
        List<ListeningExercise> exercises = new ArrayList<>();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_LISTENING_EXERCISES +
                      " WHERE " + DatabaseHelper.COLUMN_CATEGORY + " = ? ORDER BY " +
                      DatabaseHelper.COLUMN_ID;

        Cursor cursor = database.rawQuery(query, new String[]{category});

        if (cursor.moveToFirst()) {
            do {
                ListeningExercise exercise = cursorToExercise(cursor);
                exercises.add(exercise);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return exercises;
    }

    // Lấy bài tập ngẫu nhiên
    public List<ListeningExercise> getRandomExercises(int limit) {
        List<ListeningExercise> exercises = new ArrayList<>();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_LISTENING_EXERCISES +
                      " ORDER BY RANDOM() LIMIT ?";

        Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(limit)});

        if (cursor.moveToFirst()) {
            do {
                ListeningExercise exercise = cursorToExercise(cursor);
                exercises.add(exercise);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return exercises;
    }

    // Thêm bài tập mới
    public long insertExercise(ListeningExercise exercise) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_INSTRUCTION, exercise.getInstruction());
        values.put(DatabaseHelper.COLUMN_AUDIO_TEXT, exercise.getAudioText());
        values.put(DatabaseHelper.COLUMN_QUESTION, exercise.getQuestion());
        values.put(DatabaseHelper.COLUMN_OPTION_A, exercise.getOptionA());
        values.put(DatabaseHelper.COLUMN_OPTION_B, exercise.getOptionB());
        values.put(DatabaseHelper.COLUMN_OPTION_C, exercise.getOptionC());
        values.put(DatabaseHelper.COLUMN_OPTION_D, exercise.getOptionD());
        values.put(DatabaseHelper.COLUMN_CORRECT_ANSWER, exercise.getCorrectAnswer());
        values.put(DatabaseHelper.COLUMN_DIFFICULTY, exercise.getDifficulty());
        values.put(DatabaseHelper.COLUMN_CATEGORY, exercise.getCategory());

        return database.insert(DatabaseHelper.TABLE_LISTENING_EXERCISES, null, values);
    }

    // Cập nhật bài tập
    public int updateExercise(ListeningExercise exercise) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_INSTRUCTION, exercise.getInstruction());
        values.put(DatabaseHelper.COLUMN_AUDIO_TEXT, exercise.getAudioText());
        values.put(DatabaseHelper.COLUMN_QUESTION, exercise.getQuestion());
        values.put(DatabaseHelper.COLUMN_OPTION_A, exercise.getOptionA());
        values.put(DatabaseHelper.COLUMN_OPTION_B, exercise.getOptionB());
        values.put(DatabaseHelper.COLUMN_OPTION_C, exercise.getOptionC());
        values.put(DatabaseHelper.COLUMN_OPTION_D, exercise.getOptionD());
        values.put(DatabaseHelper.COLUMN_CORRECT_ANSWER, exercise.getCorrectAnswer());
        values.put(DatabaseHelper.COLUMN_DIFFICULTY, exercise.getDifficulty());
        values.put(DatabaseHelper.COLUMN_CATEGORY, exercise.getCategory());

        return database.update(DatabaseHelper.TABLE_LISTENING_EXERCISES, values,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(exercise.getId())});
    }

    // Xóa bài tập
    public void deleteExercise(long exerciseId) {
        database.delete(DatabaseHelper.TABLE_LISTENING_EXERCISES,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(exerciseId)});
    }

    // Lưu kết quả làm bài của người dùng
    public long saveUserProgress(long exerciseId, int userAnswer, boolean isCorrect, long timeSpent) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_EXERCISE_ID, exerciseId);
        values.put(DatabaseHelper.COLUMN_USER_ANSWER, userAnswer);
        values.put(DatabaseHelper.COLUMN_IS_CORRECT, isCorrect ? 1 : 0);
        values.put(DatabaseHelper.COLUMN_TIME_SPENT, timeSpent);

        return database.insert(DatabaseHelper.TABLE_USER_PROGRESS, null, values);
    }

    // Cập nhật thống kê học tập hàng ngày
    public void updateDailyStats(int totalExercises, int correctAnswers, double score, long studyTime) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Kiểm tra xem đã có thống kê cho ngày hôm nay chưa
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_LEARNING_STATS +
                      " WHERE " + DatabaseHelper.COLUMN_STAT_DATE + " = ?";
        Cursor cursor = database.rawQuery(query, new String[]{today});

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_STAT_DATE, today);
        values.put(DatabaseHelper.COLUMN_TOTAL_EXERCISES, totalExercises);
        values.put(DatabaseHelper.COLUMN_CORRECT_ANSWERS, correctAnswers);
        values.put(DatabaseHelper.COLUMN_LISTENING_SCORE, score);
        values.put(DatabaseHelper.COLUMN_STUDY_TIME, studyTime);

        if (cursor.moveToFirst()) {
            // Cập nhật thống kê hiện có
            int currentTotal = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TOTAL_EXERCISES));
            int currentCorrect = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CORRECT_ANSWERS));
            long currentTime = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDY_TIME));

            values.put(DatabaseHelper.COLUMN_TOTAL_EXERCISES, currentTotal + totalExercises);
            values.put(DatabaseHelper.COLUMN_CORRECT_ANSWERS, currentCorrect + correctAnswers);
            values.put(DatabaseHelper.COLUMN_STUDY_TIME, currentTime + studyTime);

            database.update(DatabaseHelper.TABLE_LEARNING_STATS, values,
                    DatabaseHelper.COLUMN_STAT_DATE + " = ?", new String[]{today});
        } else {
            // Tạo thống kê mới
            database.insert(DatabaseHelper.TABLE_LEARNING_STATS, null, values);
        }

        cursor.close();
    }

    // Lấy thống kê học tập
    public Cursor getDailyStats(int days) {
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_LEARNING_STATS +
                      " ORDER BY " + DatabaseHelper.COLUMN_STAT_DATE + " DESC LIMIT ?";

        return database.rawQuery(query, new String[]{String.valueOf(days)});
    }

    // Lấy tổng số bài tập đã làm
    public int getTotalCompletedExercises() {
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USER_PROGRESS;
        Cursor cursor = database.rawQuery(query, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    // Lấy số bài tập làm đúng
    public int getTotalCorrectAnswers() {
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USER_PROGRESS +
                      " WHERE " + DatabaseHelper.COLUMN_IS_CORRECT + " = 1";
        Cursor cursor = database.rawQuery(query, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    // Tính tỷ lệ chính xác
    public double getAccuracyRate() {
        int total = getTotalCompletedExercises();
        if (total == 0) return 0.0;

        int correct = getTotalCorrectAnswers();
        return (double) correct / total * 100;
    }

    // Chuyển đổi Cursor thành ListeningExercise
    private ListeningExercise cursorToExercise(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String instruction = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTRUCTION));
        String audioText = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AUDIO_TEXT));
        String question = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_QUESTION));
        String optionA = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OPTION_A));
        String optionB = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OPTION_B));
        String optionC = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OPTION_C));
        String optionD = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OPTION_D));
        int correctAnswer = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CORRECT_ANSWER));
        String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CREATED_AT));

        return new ListeningExercise(id, instruction, audioText, question,
                                   optionA, optionB, optionC, optionD,
                                   correctAnswer, difficulty, category, createdAt);
    }
}
