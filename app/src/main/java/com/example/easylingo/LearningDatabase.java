package com.example.easylingo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class LearningDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "easylingo_learning.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_LESSONS = "lesson_completions";
    private static final String TABLE_EXERCISES = "exercise_attempts";
    private static final String TABLE_QUIZZES = "quiz_attempts";

    public LearningDatabase(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + TABLE_LESSONS + " ("
                + "language TEXT NOT NULL, "
                + "level TEXT NOT NULL, "
                + "lesson_id INTEGER NOT NULL, "
                + "word_count INTEGER NOT NULL, "
                + "completed_at INTEGER NOT NULL, "
                + "PRIMARY KEY(language, level, lesson_id))");
        database.execSQL("CREATE TABLE lesson_study_sessions ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "language TEXT NOT NULL, "
                + "level TEXT NOT NULL, "
                + "lesson_id INTEGER NOT NULL, "
                + "completed_at INTEGER NOT NULL, "
                + "duration_seconds INTEGER NOT NULL)");
        database.execSQL("CREATE TABLE " + TABLE_EXERCISES + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "language TEXT NOT NULL, "
                + "level TEXT NOT NULL, "
                + "lesson_id INTEGER NOT NULL, "
                + "score INTEGER NOT NULL, "
                + "total INTEGER NOT NULL, "
                + "completed_at INTEGER NOT NULL, "
                + "duration_seconds INTEGER NOT NULL)");
        database.execSQL("CREATE TABLE " + TABLE_QUIZZES + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "language TEXT NOT NULL, "
                + "level TEXT NOT NULL, "
                + "theme TEXT NOT NULL, "
                + "score INTEGER NOT NULL, "
                + "total INTEGER NOT NULL, "
                + "exercise_score INTEGER NOT NULL, "
                + "exercise_total INTEGER NOT NULL, "
                + "details_json TEXT NOT NULL, "
                + "completed_at INTEGER NOT NULL, "
                + "duration_seconds INTEGER NOT NULL)");
        database.execSQL("CREATE INDEX quiz_attempts_completed_at ON "
                + TABLE_QUIZZES + "(completed_at)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        throw new IllegalStateException("No migration is defined for database version "
                + oldVersion + " to " + newVersion);
    }

    public void markLessonCompleted(String language, String level, int lessonId,
                                    int wordCount, long durationSeconds) {
        SQLiteDatabase database = getWritableDatabase();
        database.beginTransaction();
        try {
            Cursor existing = database.query(TABLE_LESSONS, new String[]{"lesson_id"},
                    "language = ? AND level = ? AND lesson_id = ?",
                    new String[]{language, level, String.valueOf(lessonId)},
                    null, null, null);
            boolean alreadyCompleted;
            try {
                alreadyCompleted = existing.moveToFirst();
            } finally {
                existing.close();
            }

            if (!alreadyCompleted) {
                ContentValues values = new ContentValues();
                values.put("language", language);
                values.put("level", level);
                values.put("lesson_id", lessonId);
                values.put("word_count", wordCount);
                values.put("completed_at", System.currentTimeMillis());
                database.insertOrThrow(TABLE_LESSONS, null, values);
            }
            ContentValues session = new ContentValues();
            session.put("language", language);
            session.put("level", level);
            session.put("lesson_id", lessonId);
            session.put("completed_at", System.currentTimeMillis());
            session.put("duration_seconds", Math.max(0, durationSeconds));
            database.insertOrThrow("lesson_study_sessions", null, session);
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    public void saveExerciseAttempt(String language, String level, int lessonId,
                                    int score, int total, long durationSeconds) {
        ContentValues values = new ContentValues();
        values.put("language", language);
        values.put("level", level);
        values.put("lesson_id", lessonId);
        values.put("score", score);
        values.put("total", total);
        values.put("completed_at", System.currentTimeMillis());
        values.put("duration_seconds", Math.max(0, durationSeconds));
        getWritableDatabase().insertOrThrow(TABLE_EXERCISES, null, values);
    }

    public void saveQuizAttempt(String language, String level, String theme,
                                int score, int total, int exerciseScore, int exerciseTotal,
                                String detailsJson, long durationSeconds) {
        ContentValues values = new ContentValues();
        values.put("language", language);
        values.put("level", level);
        values.put("theme", theme);
        values.put("score", score);
        values.put("total", total);
        values.put("exercise_score", exerciseScore);
        values.put("exercise_total", exerciseTotal);
        values.put("details_json", detailsJson);
        values.put("completed_at", System.currentTimeMillis());
        values.put("duration_seconds", Math.max(0, durationSeconds));
        getWritableDatabase().insertOrThrow(TABLE_QUIZZES, null, values);
    }

    public int getCompletedLessonCount() {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_LESSONS, null);
    }

    public int getCompletedLessonCountSince(long timestampMillis) {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_LESSONS
                + " WHERE completed_at >= ?", new String[]{String.valueOf(timestampMillis)});
    }

    public int getLearnedWordCount() {
        return queryCount("SELECT COALESCE(SUM(word_count), 0) FROM " + TABLE_LESSONS, null);
    }

    public int getLearnedWordCountSince(long timestampMillis) {
        return queryCount("SELECT COALESCE(SUM(word_count), 0) FROM " + TABLE_LESSONS
                + " WHERE completed_at >= ?", new String[]{String.valueOf(timestampMillis)});
    }

    public int getQuizAttemptCount() {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_QUIZZES, null);
    }

    public int getTotalQuizScore() {
        return queryCount("SELECT COALESCE(SUM(score), 0) FROM " + TABLE_QUIZZES, null);
    }

    public int getTotalQuizQuestions() {
        return queryCount("SELECT COALESCE(SUM(total), 0) FROM " + TABLE_QUIZZES, null);
    }

    public int getQuizQuestionsSince(long timestampMillis) {
        return queryCount("SELECT COALESCE(SUM(total), 0) FROM " + TABLE_QUIZZES
                + " WHERE completed_at >= ?", new String[]{String.valueOf(timestampMillis)});
    }

    public long getTotalStudySeconds() {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE((SELECT SUM(duration_seconds) FROM lesson_study_sessions"
                        + "), 0) + COALESCE((SELECT SUM(duration_seconds) FROM " + TABLE_EXERCISES
                        + "), 0) + COALESCE((SELECT SUM(duration_seconds) FROM " + TABLE_QUIZZES
                        + "), 0)", null);
        try {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        } finally {
            cursor.close();
        }
    }

    public int getQuizScoreSince(long timestampMillis) {
        return queryCount("SELECT COALESCE(SUM(score), 0) FROM " + TABLE_QUIZZES
                + " WHERE completed_at >= ?", new String[]{String.valueOf(timestampMillis)});
    }

    public int getQuizAttemptCountSince(long timestampMillis) {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_QUIZZES
                + " WHERE completed_at >= ?", new String[]{String.valueOf(timestampMillis)});
    }

    public long getStudySecondsSince(long timestampMillis) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE((SELECT SUM(duration_seconds) FROM lesson_study_sessions"
                        + " WHERE completed_at >= ?), 0) + "
                        + "COALESCE((SELECT SUM(duration_seconds) FROM " + TABLE_EXERCISES
                        + " WHERE completed_at >= ?), 0) + "
                        + "COALESCE((SELECT SUM(duration_seconds) FROM " + TABLE_QUIZZES
                        + " WHERE completed_at >= ?), 0)",
                new String[]{String.valueOf(timestampMillis), String.valueOf(timestampMillis),
                        String.valueOf(timestampMillis)});
        try {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        } finally {
            cursor.close();
        }
    }

    private int queryCount(String query, String[] selectionArgs) {
        Cursor cursor = getReadableDatabase().rawQuery(query, selectionArgs);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }
}
