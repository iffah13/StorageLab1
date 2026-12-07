package com.example.storagelab

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("TASK3", msg)
    }

    // STEP 1: PHOTO PICKER
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // STEP 2A: SAVE DOCUMENT USING SAF
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write(
                    "Receipt #001\nTotal: RM25.00\n".toByteArray()
                )
            }
            show("Saved: $it")
        }
    }

    // STEP 2B: OPEN DOCUMENT USING SAF
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()
                ?.use { reader -> reader.readText() }

            show(text ?: "Could not be read")
        }
    }

    // STEP 5: REQUEST IMAGE PERMISSION
    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        // PHOTO PICKER BUTTON
        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                )
            )
        }

        // SAVE DOCUMENT BUTTON
        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("data.json")
        }

        // OPEN DOCUMENT BUTTON
        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("application/json"))
        }

        // SAVE IMAGE BUTTON
        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        // LIST IMAGES BUTTON
        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        // PERMISSION BUTTON
        b.btnPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 33) {
                askPerm.launch(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                show("Use an API 33 or higher emulator")
            }
        }
    }

    // STEP 3: MEDIASTORE
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {

        val bmp = Bitmap.createBitmap(
            400, 400, Bitmap.Config.ARGB_8888
        )

        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "task3_${System.currentTimeMillis()}.png"
            )
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri == null) {
            show("Failed to create MediaStore entry")
            return
        }

        contentResolver.openOutputStream(uri)?.use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)

        contentResolver.update(uri, values, null, null)

        show("Saved: $uri")
    }

    // STEP 4: QUERY MEDIASTORE
    private fun listImages() {

        val proj = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            proj,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->

            show("Visible images: ${c.count}")

            val nameIdx = c.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )

            var n = 0

            while (c.moveToNext() && n < 5) {
                show(" - ${c.getString(nameIdx)}")
                n++
            }
        }
    }
}