package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    // Display output on screen and Logcat
    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 1: Write file to internal storage
        b.btnWrite.setOnClickListener {

            val name = b.etFileName.text.toString().trim()
            val text = b.etInput.text.toString()

            if (name.isBlank()) {
                show("Please enter a file name")
                return@setOnClickListener
            }

            try {
                openFileOutput(name, MODE_APPEND).use {
                    it.write(text.toByteArray())
                }

                show("Written successfully: $name")

            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }

        // STEP 2: Read file from internal storage
        b.btnRead.setOnClickListener {

            val name = b.etFileName.text.toString().trim()

            if (name.isBlank()) {
                show("Please enter a file name")
                return@setOnClickListener
            }

            try {
                openFileInput(name).bufferedReader().use { reader ->

                    var number = 1

                    reader.forEachLine {
                        show("${number++}. $it")
                    }
                }

            } catch (e: FileNotFoundException) {
                show("$name does not exist yet")

            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }

        // STEP 3: Display storage information
        b.btnInfo.setOnClickListener {

            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // STEP 4: Write temporary file to cache storage
        b.btnCache.setOnClickListener {

            try {
                File(cacheDir, "temp.txt").writeText("temporary data")

                show("Written to cacheDir")
                show("Path: ${File(cacheDir, "temp.txt").absolutePath}")

            } catch (e: Exception) {
                show("Cache error: ${e.message}")
            }
        }

        // STEP 5: Write file to external app-specific storage
        b.btnExternal.setOnClickListener {

            if (Environment.getExternalStorageState() ==
                Environment.MEDIA_MOUNTED
            ) {

                val dir = getExternalFilesDir(null)

                if (dir != null) {

                    File(dir, "ext.txt").writeText(
                        "external app-specific data"
                    )

                    show("Written to: ${dir.absolutePath}")

                } else {
                    show("External directory is unavailable")
                }

            } else {
                show("External storage is not available")
            }
        }

        // STEP 6: Read file from res/raw
        b.btnRaw.setOnClickListener {

            try {
                Scanner(resources.openRawResource(R.raw.sample)).use { sc ->

                    while (sc.hasNextLine()) {
                        show(sc.nextLine())
                    }
                }

            } catch (e: Exception) {
                show("Raw file error: ${e.message}")
            }
        }

        // STEP 7: List all internal files
        b.btnList.setOnClickListener {

            val files = fileList()

            if (files.isEmpty()) {
                show("No files found")
            } else {
                show("Files in internal storage:")

                files.forEach {
                    show(it)
                }
            }
        }

        // STEP 8: Delete a named internal file
        b.btnDelete.setOnClickListener {
            val fileName = b.etInput.text.toString().trim()

            if (fileName.isEmpty()) {
                show("Please enter a file name")
            } else {
                val deleted = deleteFile(fileName)

                if (deleted) {
                    show("File deleted successfully: $fileName")
                } else {
                    show("File not found or unable to delete: $fileName")
                }
            }
        }
    }
}