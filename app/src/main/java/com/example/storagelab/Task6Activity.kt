package com.example.storagelab

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Open or create the database
        db = openOrCreateDatabase("school", MODE_PRIVATE, null)

        // STEP 1: Create students table
        b.btnCreate.setOnClickListener {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS students (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, email TEXT)"
            )

            show("Table students is ready")
        }

        // STEP 2: Insert four students
        b.btnInsert.setOnClickListener {
            try {
                db.execSQL(
                    "INSERT INTO students (name, email) " +
                            "VALUES ('Bart', 'bart@fox.com')"
                )

                db.execSQL(
                    "INSERT INTO students (name, email) " +
                            "VALUES ('Milhouse', 'milhouse@fox.com')"
                )

                db.execSQL(
                    "INSERT INTO students (name, email) " +
                            "VALUES ('Lisa', 'lisa@fox.com')"
                )

                db.execSQL(
                    "INSERT INTO students (name, email) " +
                            "VALUES ('Ralph', 'ralph@fox.com')"
                )

                show("4 rows inserted")

            } catch (e: SQLiteException) {
                show("Insert error: ${e.message}")
            }
        }

        // STEP 3: Count students
        b.btnCount.setOnClickListener {
            try {
                db.rawQuery(
                    "SELECT COUNT(*) FROM students",
                    null
                ).use { cursor ->
                    if (cursor.moveToFirst()) {
                        show("Row count: ${cursor.getInt(0)}")
                    }
                }
            } catch (e: SQLiteException) {
                show("Database/table not ready: ${e.message}")
            }
        }

        // STEP 4: Test invalid SQL
        b.btnBad.setOnClickListener {
            try {
                db.execSQL("CREATE TABLE x (id INTEGER)")
            } catch (e: SQLiteException) {
                show("SQL Error: ${e.message}")
            }
        }

        // STEP 5: Delete database
        b.btnDrop.setOnClickListener {
            db.close()
            deleteDatabase("school")

            // Reopen an empty database connection
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)

            show("Database deleted. Create the table again.")
        }
    }

    override fun onDestroy() {
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }

        super.onDestroy()
    }
}