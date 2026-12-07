package com.example.storagelab

import android.content.ContentValues
import android.database.Cursor
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask8Binding

data class Student(
    val id: Int,
    val name: String,
    val email: String
) {
    override fun toString(): String {
        return "$id - $name ($email)"
    }
}

class Task8Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask8Binding

    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private val studentList = mutableListOf<Student>()

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun clearOutput() {
        b.tvOutput.text = ""
    }

    // STEP 1: Insert sample data if table is empty
    private fun seedIfEmpty() {

        val empty = db.rawQuery(
            "SELECT COUNT(*) FROM students", null
        ).use {
            it.moveToFirst() && it.getInt(0) == 0
        }

        if (!empty) return

        listOf(
            "Bart" to "bart@fox.com",
            "Milhouse" to "milhouse@fox.com",
            "Lisa" to "lisa@fox.com",
            "Ralph" to "ralph@fox.com"
        ).forEach { (name, email) ->

            db.insert(
                "students",
                null,
                ContentValues().apply {
                    put("name", name)
                    put("email", email)
                }
            )
        }
    }

    // STEP 2: Standard Cursor Loop
    private fun runLoop() {

        clearOutput()

        val cr = db.rawQuery(
            "SELECT id, email FROM students", null
        )

        cr.use {

            if (it.moveToFirst()) {

                do {
                    val id = it.getInt(
                        it.getColumnIndexOrThrow("id")
                    )

                    val email = it.getString(
                        it.getColumnIndexOrThrow("email")
                    )

                    show("$id: $email")

                } while (it.moveToNext())

            } else {
                show("No rows")
            }
        }
    }

    // STEP 3: Trace Cursor Position
    private fun runTrace() {

        clearOutput()

        db.rawQuery(
            "SELECT id, email FROM students", null
        ).use { cursor ->

            show("Initial position: ${cursor.position}")

            val first = cursor.moveToFirst()
            show("moveToFirst() = $first, position = ${cursor.position}")

            val next1 = cursor.moveToNext()
            show("moveToNext() = $next1, position = ${cursor.position}")

            val next2 = cursor.moveToNext()
            show("moveToNext() = $next2, position = ${cursor.position}")

            val next3 = cursor.moveToNext()
            show("moveToNext() = $next3, position = ${cursor.position}")

            val next4 = cursor.moveToNext()
            show("moveToNext() = $next4, position = ${cursor.position}")

            val position2 = cursor.moveToPosition(2)
            show("moveToPosition(2) = $position2, position = ${cursor.position}")

            if (position2) {
                show("Email at position 2: ${cursor.getString(
                    cursor.getColumnIndexOrThrow("email")
                )}")
            }
        }
    }

    // STEP 4: Test Invalid Cursor Position
    private fun runCrash() {

        clearOutput()

        db.rawQuery(
            "SELECT id, email FROM students", null
        ).use { cursor ->

            try {
                show("Current position: ${cursor.position}")

                // Read data before moveToFirst()
                val email = cursor.getString(1)

                show("Email: $email")

            } catch (e: Exception) {
                show("ERROR: ${e.javaClass.simpleName}")
                show("Cursor is not positioned on a valid row!")
            }
        }
    }

    // STEP 5: Search and Convert Rows into Student Objects
    private fun searchStudents() {

        clearOutput()
        studentList.clear()

        val keyword = b.etSearch.text.toString().trim()

        db.rawQuery(
            """
            SELECT id, name, email
            FROM students
            WHERE name LIKE ? OR email LIKE ?
            """.trimIndent(),
            arrayOf("%$keyword%", "%$keyword%")
        ).use { cursor ->

            if (cursor.moveToFirst()) {

                do {
                    val student = Student(
                        id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                        ),

                        name = cursor.getString(
                            cursor.getColumnIndexOrThrow("name")
                        ),

                        email = cursor.getString(
                            cursor.getColumnIndexOrThrow("email")
                        )
                    )

                    studentList.add(student)

                    show("Student: $student")

                } while (cursor.moveToNext())

            } else {
                show("No students found")
            }
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            studentList
        )

        b.lvStudents.adapter = adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        seedIfEmpty()

        b.btnLoop.setOnClickListener {
            runLoop()
        }

        b.btnTrace.setOnClickListener {
            runTrace()
        }

        b.btnCrash.setOnClickListener {
            runCrash()
        }

        b.btnSearch.setOnClickListener {
            searchStudents()
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}