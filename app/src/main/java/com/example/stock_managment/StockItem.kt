package com.example.stock_managment

data class StockItem(
    val itemName: String,
    val category: String,
    val quantity: Int,
    val price: Double,
    val supplier: String,
    val supplierCountry: String
)