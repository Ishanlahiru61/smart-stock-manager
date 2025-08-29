package com.example.stock_managment

import com.example.stock_managment.StockItem
import com.example.stock_managment.UsageItem
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("stock/add")
    fun addStock(@Body stock: StockItem): Call<ResponseBody>

    @POST("stock/use")
    fun useStock(@Body usage: UsageItem): Call<ResponseBody>
}