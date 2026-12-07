package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask5Binding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.catch

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 1: SAVE DATA
        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                }

                show("Saved: $name, $age")
            }
        }

        // STEP 2: READ DATA ONCE
        b.btnRead.setOnClickListener {
            lifecycleScope.launch {
                val prefs = dataStore.data.first()

                val name = prefs[Keys.NAME] ?: ""
                val age = prefs[Keys.AGE] ?: 0

                show("Read: $name, $age")
            }
        }

        // STEP 3: OBSERVE DATA CHANGES
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data
                    .catch { e ->
                        if (e is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw e
                        }
                    }
                    .map { it[Keys.NAME] ?: "(none yet)" }
                    .collect { name ->
                        b.tvLive.text = "Current name: $name"
                    }
            }
        }

        // Save dark mode preference
        b.swDark.setOnCheckedChangeListener { _, isChecked ->

            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.DARK] = isChecked
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data
                    .map { it[Keys.DARK] ?: false }
                    .collect { isDark ->

                        b.swDark.isChecked = isDark

                        if (isDark) {
                            AppCompatDelegate.setDefaultNightMode(
                                AppCompatDelegate.MODE_NIGHT_YES
                            )
                        } else {
                            AppCompatDelegate.setDefaultNightMode(
                                AppCompatDelegate.MODE_NIGHT_NO
                            )
                        }
                    }
            }
        }
    }
}