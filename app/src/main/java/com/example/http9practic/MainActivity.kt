package com.example.http9practic

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()
    private val gson = Gson()

    data class DogResponse(val message: String, val status: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnNext = findViewById<Button>(R.id.btnNext)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        loadDog(tvStatus, tvResult)
        btnNext.setOnClickListener {
            loadDog(tvStatus, tvResult)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun loadDog(tvStatus: TextView, tvResult: TextView) {
        lifecycleScope.launch {
            tvStatus.text = "Загрузка..."
            tvResult.text = ""
            try {
                val (code, body) = fetchRandomDog()
                if (code in 200..299) {
                    val dog = gson.fromJson(body, DogResponse::class.java)
                    tvStatus.text = "Код ответа: $code OK"
                    tvResult.text = dog.message
                } else {
                    tvStatus.text = "Ошибка HTTP: $code"
                }
            } catch (e: IOException) {
                tvStatus.text = "Ошибка сети: ${e.message}"
            }
        }
    }

    private suspend fun fetchRandomDog(): Pair<Int, String> = withContext(Dispatchers.IO) {
        val url = "https://dog.ceo" + "/api/breeds/image/random"
        val request = Request.Builder()
            .url(url)
            .build()
        client.newCall(request).execute().use { response ->
            response.code to response.body.string()
        }
    }
}
