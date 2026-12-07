
package com.example.storagelab

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DbHelper(context: Context) :
    SQLiteOpenHelper(context, "school.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        Log.d("LAB", "onCreate called")

        db.execSQL(
            "CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "email TEXT)"
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        Log.d("LAB", "onUpgrade $oldVersion -> $newVersion")

        db.execSQL("DROP TABLE IF EXISTS students")
        onCreate(db)
    }
}