package com.example.storagelab

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask9Binding

    private val db by lazy {
        openOrCreateDatabase(
            "import_demo",
            MODE_PRIVATE,
            null
        )
    }

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    private fun clearOutput() {
        b.tvOutput.text = ""
    }

    // STEP 1: IMPORT SQL FILE
    private fun importSql(
        database: SQLiteDatabase,
        resId: Int
    ): Int {

        var count = 0
        val query = StringBuilder()

        Scanner(resources.openRawResource(resId)).use { scan ->

            while (scan.hasNextLine()) {

                val line = scan.nextLine().trim()

                // IGNORE BLANK LINES AND COMMENTS
                if (line.isBlank() || line.startsWith("--")) {
                    continue
                }

                query.append(line).append("\n")

                // EXECUTE WHEN SEMICOLON IS FOUND
                if (query.toString().trim().endsWith(";")) {

                    database.execSQL(query.toString())

                    count++
                    query.clear()
                }
            }
        }

        // CHECK FOR INCOMPLETE STATEMENT
        if (query.isNotBlank()) {
            throw SQLException(
                "SQL statement is missing a semicolon"
            )
        }

        return count
    }

    // STEP 2: IMPORT WITH TRANSACTION
    private fun runImport() {

        clearOutput()

        try {
            db.beginTransaction()

            val count = importSql(
                db,
                R.raw.school_seed
            )

            db.setTransactionSuccessful()

            show("$count statements executed")
            show("Import successful")

        } catch (e: SQLException) {

            show("Import cancelled: ${e.message}")

        } catch (e: Exception) {

            show("Error: ${e.message}")

        } finally {

            if (db.inTransaction()) {
                db.endTransaction()
            }
        }
    }

    // STEP 3: LIST DATABASE
    private fun listDatabase() {

        clearOutput()

        try {

            // LIST LECTURERS
            db.rawQuery(
                "SELECT lecturer_id, lecturer_name FROM lecturers",
                null
            ).use { c ->

                show("--- ${c.count} lecturers ---")

                while (c.moveToNext()) {

                    val id = c.getInt(0)
                    val name = c.getString(1)

                    show("$id | $name")
                }
            }

            // LIST COURSES
            db.rawQuery(
                "SELECT code, title, credit FROM courses",
                null
            ).use { c ->

                show("")
                show("--- ${c.count} courses ---")

                while (c.moveToNext()) {

                    val code = c.getString(0)
                    val title = c.getString(1)
                    val credit = c.getInt(2)

                    show("$code | $title | $credit")
                }
            }

        } catch (e: Exception) {
            show("Error: ${e.message}")
        }
    }

    // STEP 4: RESET DATABASE AND IMPORT AGAIN
    private fun resetDatabase() {

        clearOutput()

        try {

            db.beginTransaction()

            db.execSQL("DROP TABLE IF EXISTS courses")
            db.execSQL("DROP TABLE IF EXISTS lecturers")

            val count = importSql(
                db,
                R.raw.school_seed
            )

            db.setTransactionSuccessful()

            show("Database reset successful")
            show("$count statements executed")

        } catch (e: Exception) {

            show("Reset failed: ${e.message}")

        } finally {

            if (db.inTransaction()) {
                db.endTransaction()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnImport.setOnClickListener {
            runImport()
        }

        b.btnList.setOnClickListener {
            listDatabase()
        }

        b.btnReset.setOnClickListener {
            resetDatabase()
        }
    }

    override fun onDestroy() {
        if (::b.isInitialized) {
            db.close()
        }

        super.onDestroy()
    }
}