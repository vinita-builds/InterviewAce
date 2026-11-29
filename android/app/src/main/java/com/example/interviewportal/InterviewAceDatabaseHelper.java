package com.example.interviewportal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class InterviewAceDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "InterviewAce.db";
    private static final int DATABASE_VERSION = 2;

    public InterviewAceDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "email TEXT UNIQUE NOT NULL," +
                        "education TEXT," +
                        "stream TEXT," +
                        "skills TEXT," +
                        "level TEXT," +
                        "registered_date TEXT)"
        );

        db.execSQL(
                "CREATE TABLE questions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "category TEXT NOT NULL," +
                        "question TEXT NOT NULL," +
                        "option_a TEXT," +
                        "option_b TEXT," +
                        "option_c TEXT," +
                        "option_d TEXT," +
                        "correct_answer TEXT," +
                        "explanation TEXT," +
                        "difficulty TEXT)"
        );

        db.execSQL(
                "CREATE TABLE interview_attempts (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_email TEXT," +
                        "category TEXT NOT NULL," +
                        "score INTEGER DEFAULT 0," +
                        "total_questions INTEGER DEFAULT 0," +
                        "correct INTEGER DEFAULT 0," +
                        "wrong INTEGER DEFAULT 0," +
                        "unanswered INTEGER DEFAULT 0," +
                        "timed_out INTEGER DEFAULT 0," +
                        "attempt_date TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS interview_attempts (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "user_email TEXT," +
                            "category TEXT NOT NULL," +
                            "score INTEGER DEFAULT 0," +
                            "total_questions INTEGER DEFAULT 0," +
                            "correct INTEGER DEFAULT 0," +
                            "wrong INTEGER DEFAULT 0," +
                            "unanswered INTEGER DEFAULT 0," +
                            "timed_out INTEGER DEFAULT 0," +
                            "attempt_date TEXT)"
            );
        }
    }

    public long addUser(
            String name,
            String email,
            String education,
            String stream,
            String skills,
            String level,
            String registeredDate
    ) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("education", education);
        values.put("stream", stream);
        values.put("skills", skills);
        values.put("level", level);
        values.put("registered_date", registeredDate);

        return db.insert("users", null, values);
    }

    public boolean userExists(String email) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email = ?",
                new String[]{email}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public int getUserCount() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM users",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public Cursor getAllUsers() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM users ORDER BY id DESC",
                null
        );
    }

    public Cursor getUserByEmail(String email) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM users WHERE email = ?",
                new String[]{email}
        );
    }

    public int updateUser(
            int userId,
            String name,
            String email,
            String education,
            String stream,
            String skills,
            String level
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("education", education);
        values.put("stream", stream);
        values.put("skills", skills);
        values.put("level", level);

        return db.update(
                "users",
                values,
                "id = ?",
                new String[]{String.valueOf(userId)}
        );
    }

    public int deleteUser(int userId) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                "users",
                "id = ?",
                new String[]{String.valueOf(userId)}
        );
    }

    public long addQuestion(
            String category,
            String question,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            String correctAnswer,
            String explanation,
            String difficulty
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("category", category);
        values.put("question", question);
        values.put("option_a", optionA);
        values.put("option_b", optionB);
        values.put("option_c", optionC);
        values.put("option_d", optionD);
        values.put("correct_answer", correctAnswer);
        values.put("explanation", explanation);
        values.put("difficulty", difficulty);

        return db.insert("questions", null, values);
    }

    public int getQuestionCount() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM questions",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public Cursor getAllQuestions() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM questions ORDER BY id DESC",
                null
        );
    }

    public Cursor getQuestionsByCategory(String category) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM questions WHERE category = ? ORDER BY id DESC",
                new String[]{category}
        );
    }

    public int updateQuestion(
            int questionId,
            String category,
            String question,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            String correctAnswer,
            String explanation,
            String difficulty
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("category", category);
        values.put("question", question);
        values.put("option_a", optionA);
        values.put("option_b", optionB);
        values.put("option_c", optionC);
        values.put("option_d", optionD);
        values.put("correct_answer", correctAnswer);
        values.put("explanation", explanation);
        values.put("difficulty", difficulty);

        return db.update(
                "questions",
                values,
                "id = ?",
                new String[]{String.valueOf(questionId)}
        );
    }

    public int deleteQuestion(long questionId) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                "questions",
                "id = ?",
                new String[]{String.valueOf(questionId)}
        );
    }

    public void deleteAllQuestions() {

        SQLiteDatabase db = getWritableDatabase();

        db.delete("questions", null, null);
    }

    public long saveInterviewAttempt(
            String userEmail,
            String category,
            int score,
            int totalQuestions,
            int correct,
            int wrong,
            int unanswered,
            int timedOut,
            String attemptDate
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("user_email", userEmail);
        values.put("category", category);
        values.put("score", score);
        values.put("total_questions", totalQuestions);
        values.put("correct", correct);
        values.put("wrong", wrong);
        values.put("unanswered", unanswered);
        values.put("timed_out", timedOut);
        values.put("attempt_date", attemptDate);

        return db.insert("interview_attempts", null, values);
    }

    public int getInterviewAttemptCount() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM interview_attempts",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public int getInterviewAttemptCountByCategory(String category) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM interview_attempts WHERE category = ?",
                new String[]{category}
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public Cursor getAllInterviewAttempts() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM interview_attempts ORDER BY id DESC",
                null
        );
    }

    public Cursor getInterviewAttemptsByCategory(String category) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM interview_attempts WHERE category = ? ORDER BY id DESC",
                new String[]{category}
        );
    }

    public Cursor getInterviewAttemptsByUser(String userEmail) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM interview_attempts WHERE user_email = ? ORDER BY id DESC",
                new String[]{userEmail}
        );
    }

    public double getAverageInterviewScore() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT AVG(score) FROM interview_attempts",
                null
        );

        double average = 0;

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            average = cursor.getDouble(0);
        }

        cursor.close();

        return average;
    }

    public int getTotalInterviewQuestionsAnswered() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(correct + wrong) FROM interview_attempts",
                null
        );

        int total = 0;

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    public int getTotalCorrectInterviewAnswers() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(correct) FROM interview_attempts",
                null
        );

        int total = 0;

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    public int getTotalTimedOutInterviewQuestions() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(timed_out) FROM interview_attempts",
                null
        );

        int total = 0;

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    @Override
    public void close() {
        super.close();
    }
}