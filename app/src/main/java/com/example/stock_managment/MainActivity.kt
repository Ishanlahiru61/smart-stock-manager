package com.example.stock_managment

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.stock_managment.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnAddStock.setOnClickListener {
            startActivity(Intent(this, AddStockActivity::class.java))
        }

        binding.btnRetrieveStock.setOnClickListener {
            startActivity(Intent(this, RetrieveStockActivity::class.java))
        }
    }
}
