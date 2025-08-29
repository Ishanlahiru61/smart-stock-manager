package com.example.stock_managment

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.stock_managment.databinding.ActivityRetrieveStockBinding
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RetrieveStockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRetrieveStockBinding

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { image ->
        if (image != null) {
            processImage(image)
        }
    }

    private val requestCameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRetrieveStockBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.btnOpenCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                cameraLauncher.launch(null)
            } else {
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }
        }


        binding.btnSubmitRetrieve.setOnClickListener {
            val usage = UsageItem(
                category = binding.etCategory.text.toString(),
                itemName = binding.etItemName.text.toString(),
                quantity = binding.etQuantity.text.toString().toIntOrNull() ?: 0,
                description = binding.etTask.text.toString()
            )

            RetrofitClient.instance.useStock(usage).enqueue(object : Callback<okhttp3.ResponseBody> {
                override fun onResponse(call: Call<okhttp3.ResponseBody>, response: Response<okhttp3.ResponseBody>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@RetrieveStockActivity, "Stock retrieved", Toast.LENGTH_SHORT).show()
                        clearFields()
                    } else {
                        Toast.makeText(this@RetrieveStockActivity, "Failed: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<okhttp3.ResponseBody>, t: Throwable) {
                    Toast.makeText(this@RetrieveStockActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun processImage(image: Bitmap) {
        val inputImage = InputImage.fromBitmap(image, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val lines = visionText.text.split("\n")
                val extracted = mutableMapOf<String, String>()
                lines.forEach {
                    val lower = it.lowercase()
                    when {
                        lower.contains("category") -> extracted["category"] = it.substringAfter(":").trim()
                        lower.contains("item") -> extracted["itemName"] = it.substringAfter(":").trim()
                        lower.contains("quantity") -> extracted["quantity"] = it.substringAfter(":").trim()
                        lower.contains("description") -> extracted["description"] = it.substringAfter(":").trim()
                    }
                }

                showConfirmationDialog(extracted)
            }
            .addOnFailureListener {
                Toast.makeText(this, "OCR failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showConfirmationDialog(data: Map<String, String>) {
        val category = data["category"] ?: ""
        val itemName = data["itemName"] ?: ""
        val quantity = data["quantity"] ?: ""
        val description = data["description"] ?: ""

        val message = """
            Category: $category
            Item Name: $itemName
            Quantity: $quantity
            Description: $description
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Confirm Stock Details")
            .setMessage(message)
            .setPositiveButton("Save") { _, _ ->
                binding.etCategory.setText(category)
                binding.etItemName.setText(itemName)
                binding.etQuantity.setText(quantity)
                binding.etTask.setText(description)

                val usage = UsageItem(
                    category = category,
                    itemName = itemName,
                    quantity = quantity.toIntOrNull() ?: 0,
                    description = description
                )

                RetrofitClient.instance.useStock(usage)
                    .enqueue(object : Callback<okhttp3.ResponseBody> {
                        override fun onResponse(call: Call<okhttp3.ResponseBody>, response: Response<okhttp3.ResponseBody>) {
                            if (response.isSuccessful) {
                                Toast.makeText(this@RetrieveStockActivity, "Stock retrieved", Toast.LENGTH_SHORT).show()
                                clearFields()
                            } else {
                                Toast.makeText(this@RetrieveStockActivity, "Failed: ${response.message()}", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onFailure(call: Call<okhttp3.ResponseBody>, t: Throwable) {
                            Toast.makeText(this@RetrieveStockActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearFields() {
        binding.etCategory.text?.clear()
        binding.etItemName.text?.clear()
        binding.etQuantity.text?.clear()
        binding.etTask.text?.clear()
    }
}
