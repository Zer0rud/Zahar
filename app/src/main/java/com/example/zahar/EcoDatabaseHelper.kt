package com.example.zahar

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class EcoDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "eco_clicker.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE user_progress (
                id INTEGER PRIMARY KEY,
                player_name TEXT,
                leaves INTEGER,
                total_tapped INTEGER,
                daily_claimed INTEGER
            )
        """)
        db.execSQL("CREATE TABLE boosts (id INTEGER PRIMARY KEY, count INTEGER)")
        db.execSQL("CREATE TABLE quests (id INTEGER PRIMARY KEY, completed INTEGER)")

        // Начальные данные
        val initialValues = ContentValues().apply {
            put("id", 1)
            put("player_name", "")
            put("leaves", 100)
            put("total_tapped", 0)
            put("daily_claimed", 0)
        }
        db.insert("user_progress", null, initialValues)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS user_progress")
        db.execSQL("DROP TABLE IF EXISTS boosts")
        db.execSQL("DROP TABLE IF EXISTS quests")
        onCreate(db)
    }

    fun getPlayerName(): String {
        val cursor = readableDatabase.rawQuery("SELECT player_name FROM user_progress WHERE id = 1", null)
        return if (cursor.moveToFirst()) cursor.getString(0).also { cursor.close() } else ""
    }

    fun savePlayerName(name: String) {
        val cv = ContentValues().apply { put("player_name", name) }
        writableDatabase.update("user_progress", cv, "id = 1", null)
    }

    fun getLeaves(): Long {
        val cursor = readableDatabase.rawQuery("SELECT leaves FROM user_progress WHERE id = 1", null)
        return if (cursor.moveToFirst()) cursor.getLong(0).also { cursor.close() } else 0L
    }

    fun getTotalTapped(): Long {
        val cursor = readableDatabase.rawQuery("SELECT total_tapped FROM user_progress WHERE id = 1", null)
        return if (cursor.moveToFirst()) cursor.getLong(0).also { cursor.close() } else 0L
    }

    fun isDailyClaimed(): Boolean {
        val cursor = readableDatabase.rawQuery("SELECT daily_claimed FROM user_progress WHERE id = 1", null)
        return if (cursor.moveToFirst()) (cursor.getInt(0) == 1).also { cursor.close() } else false
    }

    fun saveProgress(leaves: Long, totalTapped: Long, dailyClaimed: Boolean) {
        val cv = ContentValues().apply {
            put("leaves", leaves)
            put("total_tapped", totalTapped)
            put("daily_claimed", if (dailyClaimed) 1 else 0)
        }
        writableDatabase.update("user_progress", cv, "id = 1", null)
    }

    fun getBoostCount(boostId: Int): Int {
        val cursor = readableDatabase.rawQuery("SELECT count FROM boosts WHERE id = ?", arrayOf(boostId.toString()))
        return if (cursor.moveToFirst()) cursor.getInt(0).also { cursor.close() } else 0
    }

    fun saveBoostCount(boostId: Int, count: Int) {
        val cv = ContentValues().apply {
            put("id", boostId)
            put("count", count)
        }
        writableDatabase.insertWithOnConflict("boosts", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun isQuestCompleted(questId: Int): Boolean {
        val cursor = readableDatabase.rawQuery("SELECT completed FROM quests WHERE id = ?", arrayOf(questId.toString()))
        return if (cursor.moveToFirst()) (cursor.getInt(0) == 1).also { cursor.close() } else false
    }

    fun saveQuestCompleted(questId: Int) {
        val cv = ContentValues().apply {
            put("id", questId)
            put("completed", 1)
        }
        writableDatabase.insertWithOnConflict("quests", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }
}
