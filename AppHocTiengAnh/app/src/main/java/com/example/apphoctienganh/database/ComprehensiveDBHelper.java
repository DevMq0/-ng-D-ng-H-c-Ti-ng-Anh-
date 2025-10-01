package com.example.apphoctienganh.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ComprehensiveDBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "english_learning_complete.db";
    private static final int DATABASE_VERSION = 1;

    // Bảng từ vựng
    public static final String TABLE_VOCABULARY = "vocabulary";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_ENGLISH_WORD = "english_word";
    public static final String COLUMN_VIETNAMESE_MEANING = "vietnamese_meaning";
    public static final String COLUMN_PRONUNCIATION = "pronunciation";
    public static final String COLUMN_PART_OF_SPEECH = "part_of_speech";
    public static final String COLUMN_EXAMPLE_SENTENCE = "example_sentence";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_CREATED_AT = "created_at";

    // Bảng trắc nghiệm
    public static final String TABLE_MULTIPLE_CHOICE = "multiple_choice";
    public static final String COLUMN_QUESTION_TEXT = "question_text";
    public static final String COLUMN_OPTION_A = "option_a";
    public static final String COLUMN_OPTION_B = "option_b";
    public static final String COLUMN_OPTION_C = "option_c";
    public static final String COLUMN_OPTION_D = "option_d";
    public static final String COLUMN_CORRECT_ANSWER = "correct_answer";
    public static final String COLUMN_EXPLANATION = "explanation";

    // Bảng sắp xếp câu
    public static final String TABLE_SENTENCE_ARRANGEMENT = "sentence_arrangement";
    public static final String COLUMN_ORIGINAL_SENTENCE = "original_sentence";
    public static final String COLUMN_SHUFFLED_WORDS = "shuffled_words";
    public static final String COLUMN_HINT = "hint";

    // Bảng điền khuyết
    public static final String TABLE_FILL_BLANKS = "fill_blanks";
    public static final String COLUMN_SENTENCE_WITH_BLANKS = "sentence_with_blanks";
    public static final String COLUMN_CORRECT_WORDS = "correct_words";
    public static final String COLUMN_BLANK_POSITIONS = "blank_positions";

    // Bảng luyện nghe
    public static final String TABLE_LISTENING = "listening_exercises";
    public static final String COLUMN_INSTRUCTION = "instruction";
    public static final String COLUMN_AUDIO_TEXT = "audio_text";
    public static final String COLUMN_QUESTION = "question";

    // Bảng xếp hạng
    public static final String TABLE_USER_RANKINGS = "user_rankings";
    public static final String COLUMN_USER_NAME = "user_name";
    public static final String COLUMN_TOTAL_SCORE = "total_score";
    public static final String COLUMN_VOCABULARY_SCORE = "vocabulary_score";
    public static final String COLUMN_LISTENING_SCORE = "listening_score";
    public static final String COLUMN_GRAMMAR_SCORE = "grammar_score";
    public static final String COLUMN_LEVEL = "level";
    public static final String COLUMN_ACHIEVEMENTS = "achievements";

    // Bảng tiến độ học tập
    public static final String TABLE_USER_PROGRESS = "user_progress";
    public static final String COLUMN_EXERCISE_ID = "exercise_id";
    public static final String COLUMN_EXERCISE_TYPE = "exercise_type";
    public static final String COLUMN_USER_ANSWER = "user_answer";
    public static final String COLUMN_IS_CORRECT = "is_correct";
    public static final String COLUMN_ATTEMPT_DATE = "attempt_date";
    public static final String COLUMN_TIME_SPENT = "time_spent";

    private static ComprehensiveDBHelper instance;

    private ComprehensiveDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized ComprehensiveDBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ComprehensiveDBHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createAllTables(db);
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop và tạo lại tất cả bảng
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_RANKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FILL_BLANKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SENTENCE_ARRANGEMENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MULTIPLE_CHOICE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LISTENING);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VOCABULARY);
        onCreate(db);
    }

    private void createAllTables(SQLiteDatabase db) {
        // 1. Bảng từ vựng
        String createVocabularyTable = "CREATE TABLE " + TABLE_VOCABULARY + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ENGLISH_WORD + " TEXT NOT NULL UNIQUE, " +
                COLUMN_VIETNAMESE_MEANING + " TEXT NOT NULL, " +
                COLUMN_PRONUNCIATION + " TEXT, " +
                COLUMN_PART_OF_SPEECH + " TEXT, " +
                COLUMN_EXAMPLE_SENTENCE + " TEXT, " +
                COLUMN_DIFFICULTY + " TEXT DEFAULT 'BEGINNER', " +
                COLUMN_CATEGORY + " TEXT DEFAULT 'GENERAL', " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        // 2. Bảng trắc nghiệm
        String createMultipleChoiceTable = "CREATE TABLE " + TABLE_MULTIPLE_CHOICE + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_QUESTION_TEXT + " TEXT NOT NULL, " +
                COLUMN_OPTION_A + " TEXT NOT NULL, " +
                COLUMN_OPTION_B + " TEXT NOT NULL, " +
                COLUMN_OPTION_C + " TEXT NOT NULL, " +
                COLUMN_OPTION_D + " TEXT NOT NULL, " +
                COLUMN_CORRECT_ANSWER + " INTEGER NOT NULL, " +
                COLUMN_EXPLANATION + " TEXT, " +
                COLUMN_DIFFICULTY + " TEXT DEFAULT 'BEGINNER', " +
                COLUMN_CATEGORY + " TEXT DEFAULT 'GRAMMAR', " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        // 3. Bảng luyện nghe
        String createListeningTable = "CREATE TABLE " + TABLE_LISTENING + " (" +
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
                COLUMN_CATEGORY + " TEXT DEFAULT 'LISTENING', " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        // 4. Bảng sắp xếp câu
        String createSentenceArrangementTable = "CREATE TABLE " + TABLE_SENTENCE_ARRANGEMENT + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ORIGINAL_SENTENCE + " TEXT NOT NULL, " +
                COLUMN_SHUFFLED_WORDS + " TEXT NOT NULL, " +
                COLUMN_HINT + " TEXT, " +
                COLUMN_DIFFICULTY + " TEXT DEFAULT 'BEGINNER', " +
                COLUMN_CATEGORY + " TEXT DEFAULT 'GRAMMAR', " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        // 5. Bảng điền khuyết
        String createFillBlanksTable = "CREATE TABLE " + TABLE_FILL_BLANKS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_SENTENCE_WITH_BLANKS + " TEXT NOT NULL, " +
                COLUMN_CORRECT_WORDS + " TEXT NOT NULL, " +
                COLUMN_BLANK_POSITIONS + " TEXT, " +
                COLUMN_HINT + " TEXT, " +
                COLUMN_DIFFICULTY + " TEXT DEFAULT 'BEGINNER', " +
                COLUMN_CATEGORY + " TEXT DEFAULT 'VOCABULARY', " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        // 6. Bảng xếp hạng
        String createUserRankingsTable = "CREATE TABLE " + TABLE_USER_RANKINGS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT NOT NULL UNIQUE, " +
                COLUMN_TOTAL_SCORE + " INTEGER DEFAULT 0, " +
                COLUMN_VOCABULARY_SCORE + " INTEGER DEFAULT 0, " +
                COLUMN_LISTENING_SCORE + " INTEGER DEFAULT 0, " +
                COLUMN_GRAMMAR_SCORE + " INTEGER DEFAULT 0, " +
                COLUMN_LEVEL + " TEXT DEFAULT 'BEGINNER', " +
                COLUMN_ACHIEVEMENTS + " TEXT, " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";

        // 7. Bảng tiến độ học tập
        String createUserProgressTable = "CREATE TABLE " + TABLE_USER_PROGRESS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EXERCISE_ID + " INTEGER NOT NULL, " +
                COLUMN_EXERCISE_TYPE + " TEXT NOT NULL, " +
                COLUMN_USER_ANSWER + " TEXT, " +
                COLUMN_IS_CORRECT + " INTEGER NOT NULL, " +
                COLUMN_ATTEMPT_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COLUMN_TIME_SPENT + " INTEGER DEFAULT 0" +
                ")";

        // Tạo tất cả bảng
        db.execSQL(createVocabularyTable);
        db.execSQL(createMultipleChoiceTable);
        db.execSQL(createListeningTable);
        db.execSQL(createSentenceArrangementTable);
        db.execSQL(createFillBlanksTable);
        db.execSQL(createUserRankingsTable);
        db.execSQL(createUserProgressTable);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // Dữ liệu mẫu từ vựng
        String[] vocabularySamples = {
            "INSERT INTO " + TABLE_VOCABULARY + " (" + COLUMN_ENGLISH_WORD + ", " + COLUMN_VIETNAMESE_MEANING + ", " + COLUMN_PRONUNCIATION + ", " + COLUMN_PART_OF_SPEECH + ", " + COLUMN_EXAMPLE_SENTENCE + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('hello', 'xin chào', '/həˈloʊ/', 'interjection', 'Hello, how are you?', 'BEGINNER', 'GREETING')",

            "INSERT INTO " + TABLE_VOCABULARY + " (" + COLUMN_ENGLISH_WORD + ", " + COLUMN_VIETNAMESE_MEANING + ", " + COLUMN_PRONUNCIATION + ", " + COLUMN_PART_OF_SPEECH + ", " + COLUMN_EXAMPLE_SENTENCE + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('book', 'sách', '/bʊk/', 'noun', 'I am reading a book.', 'BEGINNER', 'EDUCATION')",

            "INSERT INTO " + TABLE_VOCABULARY + " (" + COLUMN_ENGLISH_WORD + ", " + COLUMN_VIETNAMESE_MEANING + ", " + COLUMN_PRONUNCIATION + ", " + COLUMN_PART_OF_SPEECH + ", " + COLUMN_EXAMPLE_SENTENCE + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('beautiful', 'đẹp', '/ˈbjuːtɪfəl/', 'adjective', 'She is a beautiful girl.', 'INTERMEDIATE', 'DESCRIPTION')"
        };

        // Dữ liệu mẫu trắc nghiệm
        String[] multipleChoiceSamples = {
            "INSERT INTO " + TABLE_MULTIPLE_CHOICE + " (" + COLUMN_QUESTION_TEXT + ", " + COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " + COLUMN_CORRECT_ANSWER + ", " + COLUMN_EXPLANATION + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('What is the past tense of \"go\"?', 'goed', 'went', 'gone', 'going', 1, 'The past tense of \"go\" is \"went\".', 'BEGINNER', 'GRAMMAR')",

            "INSERT INTO " + TABLE_MULTIPLE_CHOICE + " (" + COLUMN_QUESTION_TEXT + ", " + COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " + COLUMN_CORRECT_ANSWER + ", " + COLUMN_EXPLANATION + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('Choose the correct article: ___ apple', 'a', 'an', 'the', 'no article', 1, 'Use \"an\" before words starting with vowel sounds.', 'BEGINNER', 'GRAMMAR')"
        };

        // Dữ liệu mẫu sắp xếp câu
        String[] sentenceArrangementSamples = {
            "INSERT INTO " + TABLE_SENTENCE_ARRANGEMENT + " (" + COLUMN_ORIGINAL_SENTENCE + ", " + COLUMN_SHUFFLED_WORDS + ", " + COLUMN_HINT + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('I am a student', 'student|a|am|I', 'Start with the subject \"I\"', 'BEGINNER', 'BASIC')",

            "INSERT INTO " + TABLE_SENTENCE_ARRANGEMENT + " (" + COLUMN_ORIGINAL_SENTENCE + ", " + COLUMN_SHUFFLED_WORDS + ", " + COLUMN_HINT + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('She likes to read books', 'books|read|to|likes|She', 'Subject + verb + infinitive', 'INTERMEDIATE', 'HOBBY')"
        };

        // Dữ liệu mẫu điền khuyết
        String[] fillBlanksSamples = {
            "INSERT INTO " + TABLE_FILL_BLANKS + " (" + COLUMN_SENTENCE_WITH_BLANKS + ", " + COLUMN_CORRECT_WORDS + ", " + COLUMN_BLANK_POSITIONS + ", " + COLUMN_HINT + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('My name ___ John', 'is', '2', 'Use the correct form of \"be\"', 'BEGINNER', 'BASIC')",

            "INSERT INTO " + TABLE_FILL_BLANKS + " (" + COLUMN_SENTENCE_WITH_BLANKS + ", " + COLUMN_CORRECT_WORDS + ", " + COLUMN_BLANK_POSITIONS + ", " + COLUMN_HINT + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('I ___ to school every day', 'go', '1', 'Present simple tense', 'BEGINNER', 'DAILY')"
        };

        // Dữ liệu mẫu luyện nghe
        String[] listeningSamples = {
            "INSERT INTO " + TABLE_LISTENING + " (" + COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " + COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " + COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('Listen to the greeting:', 'Hello! How are you today?', 'What is the person saying?', 'Goodbye', 'Hello! How are you today?', 'Thank you', 'Sorry', 1, 'BEGINNER', 'GREETING')",

            "INSERT INTO " + TABLE_LISTENING + " (" + COLUMN_INSTRUCTION + ", " + COLUMN_AUDIO_TEXT + ", " + COLUMN_QUESTION + ", " + COLUMN_OPTION_A + ", " + COLUMN_OPTION_B + ", " + COLUMN_OPTION_C + ", " + COLUMN_OPTION_D + ", " + COLUMN_CORRECT_ANSWER + ", " + COLUMN_DIFFICULTY + ", " + COLUMN_CATEGORY + ") VALUES " +
            "('Listen to the introduction:', 'My name is Sarah. I am a teacher.', 'What is Sarah\\'s job?', 'Student', 'Teacher', 'Doctor', 'Engineer', 1, 'BEGINNER', 'INTRODUCTION')"
        };

        // Chèn dữ liệu mẫu
        for (String sql : vocabularySamples) {
            db.execSQL(sql);
        }
        for (String sql : multipleChoiceSamples) {
            db.execSQL(sql);
        }
        for (String sql : sentenceArrangementSamples) {
            db.execSQL(sql);
        }
        for (String sql : fillBlanksSamples) {
            db.execSQL(sql);
        }
        for (String sql : listeningSamples) {
            db.execSQL(sql);
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    // Thêm methods để hỗ trợ LuyenNgheTestActivity
    public void saveUserProgress(long exerciseId, int userAnswer, boolean isCorrect, long timeSpent) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            android.content.ContentValues values = new android.content.ContentValues();
            values.put(COLUMN_EXERCISE_ID, exerciseId);
            values.put(COLUMN_EXERCISE_TYPE, "LISTENING");
            values.put(COLUMN_USER_ANSWER, String.valueOf(userAnswer));
            values.put(COLUMN_IS_CORRECT, isCorrect ? 1 : 0);
            values.put(COLUMN_TIME_SPENT, timeSpent);

            db.insert(TABLE_USER_PROGRESS, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateDailyStats(int totalExercises, int correctAnswers, double score, long studyTime) {
        try {
            // This is a placeholder implementation
            // You can implement daily statistics tracking here
            SQLiteDatabase db = this.getWritableDatabase();

            String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());

            // For now, just log the stats (you can implement actual stats table later)
            android.util.Log.d("DailyStats", "Date: " + today +
                ", Total: " + totalExercises +
                ", Correct: " + correctAnswers +
                ", Score: " + score +
                ", Time: " + studyTime);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Thêm method để lấy tất cả bài tập luyện nghe
    public java.util.List<ListeningExercise> getAllListeningExercises() {
        java.util.List<ListeningExercise> exercises = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = null;

        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_LISTENING +
                                " ORDER BY " + COLUMN_ID, null);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String instruction = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INSTRUCTION));
                String audioText = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUDIO_TEXT));
                String question = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION));
                String optionA = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_A));
                String optionB = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_B));
                String optionC = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_C));
                String optionD = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_D));
                int correctAnswer = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CORRECT_ANSWER));

                ListeningExercise exercise = new ListeningExercise(id, instruction, audioText, question,
                    java.util.Arrays.asList(optionA, optionB, optionC, optionD), correctAnswer);
                exercises.add(exercise);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }

        return exercises;
    }

    // Inner class ListeningExercise để tương thích
    public static class ListeningExercise {
        private long id;
        public String instruction;
        public String audioText;
        public String question;
        public java.util.List<String> options;
        public int correctAnswer;

        public ListeningExercise(long id, String instruction, String audioText, String question,
                               java.util.List<String> options, int correctAnswer) {
            this.id = id;
            this.instruction = instruction;
            this.audioText = audioText;
            this.question = question;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }

        public ListeningExercise(String instruction, String audioText, String question,
                               java.util.List<String> options, int correctAnswer) {
            this.id = 0; // Default ID for fallback data
            this.instruction = instruction;
            this.audioText = audioText;
            this.question = question;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }

        // Getters
        public long getId() { return id; }
        public String getInstruction() { return instruction; }
        public String getAudioText() { return audioText; }
        public String getQuestion() { return question; }
        public java.util.List<String> getOptions() { return options; }
        public int getCorrectAnswer() { return correctAnswer; }

        // Setters
        public void setId(long id) { this.id = id; }
        public void setInstruction(String instruction) { this.instruction = instruction; }
        public void setAudioText(String audioText) { this.audioText = audioText; }
        public void setQuestion(String question) { this.question = question; }
        public void setOptions(java.util.List<String> options) { this.options = options; }
        public void setCorrectAnswer(int correctAnswer) { this.correctAnswer = correctAnswer; }
    }
}
