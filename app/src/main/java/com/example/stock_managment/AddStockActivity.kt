package com.example.stock_managment

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.stock_managment.databinding.ActivityAddStockBinding
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddStockActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddStockBinding

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                cameraLauncher.launch(null)
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { image ->
            if (image != null) {
                processImage(image)
            } else {
                Toast.makeText(this, "No image captured", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddStockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnOpenCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                cameraLauncher.launch(null)
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        binding.btnSubmitAddStock.setOnClickListener {
            try {
                addStockFromFields()
            } catch (e: Exception) {
                Toast.makeText(this, "Please fill valid details", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addStockFromFields() {
        val item = StockItem(
            itemName = binding.etItemName.text.toString(),
            category = binding.etCategory.text.toString(),
            quantity = binding.etQuantity.text.toString().toIntOrNull() ?: 0,
            price = binding.etPrice.text.toString().toDoubleOrNull() ?: 0.0,
            supplier = binding.etSupplierName.text.toString(),
            supplierCountry = binding.etSupplierCountry.text.toString()
        )

        RetrofitClient.instance.addStock(item).enqueue(object : Callback<okhttp3.ResponseBody> {
            override fun onResponse(
                call: Call<okhttp3.ResponseBody>,
                response: Response<okhttp3.ResponseBody>
            ) {
                Toast.makeText(
                    this@AddStockActivity,
                    if (response.isSuccessful) "Stock added successfully" else "Add failed: ${response.message()}",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onFailure(call: Call<okhttp3.ResponseBody>, t: Throwable) {
                Toast.makeText(this@AddStockActivity, "Error: ${t.message}", Toast.LENGTH_SHORT)
                    .show()
            }
        })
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
                        "category" in lower -> extracted["category"] = it.substringAfter(":").trim()
                        "item" in lower -> extracted["itemName"] = it.substringAfter(":").trim()
                        "quantity" in lower -> extracted["quantity"] = it.substringAfter(":").trim()
                        "price" in lower -> extracted["price"] = it.substringAfter(":").trim()
                        "supplier" in lower -> extracted["supplier"] = it.substringAfter(":").trim()
                        "country" in lower -> extracted["supplierCountry"] = it.substringAfter(":").trim()
                    }
                }

                showConfirmationDialog(extracted)
            }
            .addOnFailureListener {
                Toast.makeText(this, "OCR failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showConfirmationDialog(data: Map<String, String>) {
        val message = """
            Category: ${data["category"] ?: ""}
            Item Name: ${data["itemName"] ?: ""}
            Quantity: ${data["quantity"] ?: ""}
            Price: ${data["price"] ?: ""}
            Supplier: ${data["supplier"] ?: ""}
            Country: ${data["supplierCountry"] ?: ""}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Confirm Stock Details")
            .setMessage(message)
            .setPositiveButton("Save") { _, _ ->
                try {
                    binding.etCategory.setText(data["category"])
                    binding.etItemName.setText(data["itemName"])
                    binding.etQuantity.setText(data["quantity"])
                    binding.etPrice.setText(data["price"])
                    binding.etSupplierName.setText(data["supplier"])
                    binding.etSupplierCountry.setText(data["supplierCountry"])
                    addStockFromFields()
                } catch (e: Exception) {
                    Toast.makeText(this, "Invalid data format", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
