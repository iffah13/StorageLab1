package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask7Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 3: INSERT STUDENT
        b.btnInsert.setOnClickListener {

            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (name.isEmpty() || !email.contains("@")) {
                show("Please enter a valid name and email")
                return@setOnClickListener
            }

            val existing = db.rawQuery(
                "SELECT id FROM students WHERE email = ?",
                arrayOf(email)
            )

            val emailExists = existing.use {
                it.moveToFirst()
            }

            if (emailExists) {
                show("Email already exists")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("name", name)
                put("email", email)
            }

            val rowId = db.insert("students", null, cv)

            show(
                if (rowId == -1L) "Insert failed"
                else "New row, id = $rowId"
            )
        }

        // STEP 4: LIST STUDENTS
        b.btnList.setOnClickListener {
            listStudents()
        }

        // STEP 5: UPDATE STUDENT
        b.btnUpdate.setOnClickListener {

            val id = b.etId.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (id.isEmpty() || !email.contains("@")) {
                show("Enter a valid ID and email")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("email", email)
            }

            val rows = db.update(
                "students",
                cv,
                "id = ?",
                arrayOf(id)
            )

            show("$rows rows updated")
        }

        // STEP 6: DELETE STUDENT WITH CONFIRMATION
        b.btnDelete.setOnClickListener {

            val id = b.etId.text.toString().trim()

            if (id.isEmpty()) {
                show("Please enter student ID")
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete student ID $id?")
                .setPositiveButton("Yes") { _, _ ->

                    val rows = db.delete(
                        "students",
                        "id = ?",
                        arrayOf(id)
                    )

                    show("$rows rows deleted")
                }
                .setNegativeButton("No", null)
                .show()
        }

        // STEP 7: UNSAFE SEARCH - SQL INJECTION DEMO
        b.btnSearchUnsafe.setOnClickListener {

            val q = b.etName.text.toString()

            db.rawQuery(
                "SELECT id, name FROM students WHERE name = '$q'",
                null
            ).use { c ->

                show("[unsafe] ${c.count} results")
            }
        }

        // STEP 8: SAFE SEARCH
        b.btnSearchSafe.setOnClickListener {

            val q = b.etName.text.toString()

            db.rawQuery(
                "SELECT id, name FROM students WHERE name = ?",
                arrayOf(q)
            ).use { c ->

                show("[safe] ${c.count} results")
            }
        }
    }

    // LIST ALL STUDENTS
    private fun listStudents() {

        db.rawQuery(
            "SELECT id, name, email FROM students",
            null
        ).use { c ->

            show("Student List:")

            if (c.count == 0) {
                show("No students found")
            }

            while (c.moveToNext()) {

                val id = c.getInt(0)
                val name = c.getString(1)
                val email = c.getString(2)

                show("$id. $name - $email")
            }

            show("Total students: ${c.count}")
        }
    }

    override fun onDestroy() {
        if (::b.isInitialized) {
            helper.close()
        }

        super.onDestroy()
    }
}
