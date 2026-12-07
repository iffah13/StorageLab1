
package com.example.storagelab

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Task 2
        binding.btnTask2.setOnClickListener {
            startActivity(Intent(this, Task2Activity::class.java))
        }

        // Task 3
        binding.btnTask3.setOnClickListener {
            startActivity(Intent(this, Task3Activity::class.java))
        }

        // Task 4
        binding.btnTask4.setOnClickListener {
            startActivity(Intent(this, Task4Activity::class.java))
        }

        // Task 5
        binding.btnTask5.setOnClickListener {
            startActivity(Intent(this, Task5Activity::class.java))
        }

        // Task 6
        binding.btnTask6.setOnClickListener {
            startActivity(Intent(this, Task6Activity::class.java))
        }

        // Task 7
        binding.btnTask7.setOnClickListener {
            startActivity(Intent(this, Task7Activity::class.java))
        }
    }
}
