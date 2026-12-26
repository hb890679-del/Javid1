package com.searchvault.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

class VaultDb(context: Context) :
    SQLiteOpenHelper(context, "searchvault.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                source TEXT NOT NULL,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                deleted INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS records")
        onCreate(db)
    }

    fun insertRecord(source: String, title: String, body: String): Long {
        val values = ContentValues().apply {
            put("source", source)
            put("title", title)
            put("body", body)
            put("created_at", System.currentTimeMillis())
            put("deleted", 0)
        }
        return writableDatabase.insert("records", null, values)
    }

    fun queryJson(query: String, includeDeleted: Boolean): String {
        val whereDeleted = if (includeDeleted) "deleted = 1" else "deleted = 0"
        val cursor = if (query.isBlank()) {
            readableDatabase.rawQuery(
                "SELECT id, source, title, body, created_at, deleted FROM records WHERE $whereDeleted ORDER BY id DESC LIMIT 200",
                null
            )
        } else {
            val like = "%${query.trim()}%"
            readableDatabase.rawQuery(
                "SELECT id, source, title, body, created_at, deleted FROM records WHERE $whereDeleted AND (title LIKE ? OR body LIKE ? OR source LIKE ?) ORDER BY id DESC LIMIT 200",
                arrayOf(like, like, like)
            )
        }

        val arr = JSONArray()
        cursor.use {
            while (it.moveToNext()) {
                val obj = JSONObject().apply {
                    put("id", it.getLong(0))
                    put("source", it.getString(1))
                    put("title", it.getString(2))
                    put("body", it.getString(3))
                    put("createdAt", it.getLong(4))
                    put("deleted", it.getInt(5) == 1)
                }
                arr.put(obj)
            }
        }
        return arr.toString()
    }

    fun setDeleted(id: Long, deleted: Boolean) {
        val values = ContentValues().apply {
            put("deleted", if (deleted) 1 else 0)
        }
        writableDatabase.update("records", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteForever(id: Long) {
        writableDatabase.delete("records", "id = ?", arrayOf(id.toString()))
    }
}
