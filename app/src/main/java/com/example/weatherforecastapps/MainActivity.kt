package com.example.weatherforecastapps

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL

class MainActivity : AppCompatActivity() {
    private lateinit var cityEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var temperatureTextView: TextView
    private lateinit var conditionTextView: TextView
    private lateinit var cityNameTextView: TextView
    private lateinit var humidityTextView: TextView
    private lateinit var windSpeedTextView: TextView
    private lateinit var loadingProgressBar: ProgressBar

    private val API_KEY = "7f153c7403afaef2fd33f1696a32a263"
    private val BASE_URL = "https://api.openweathermap.org/data/2.5/weather"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()

        searchButton.setOnClickListener {
            val city = cityEditText.text.toString().trim()
            if (city.isNotEmpty()) {
                fetchWeather(city)
            } else {
                Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initializeViews() {
        cityEditText = findViewById(R.id.cityEditText)
        searchButton = findViewById(R.id.searchButton)
        temperatureTextView = findViewById(R.id.temperatureTextView)
        conditionTextView = findViewById(R.id.conditionTextView)
        cityNameTextView = findViewById(R.id.cityNameTextView)
        humidityTextView = findViewById(R.id.humidityTextView)
        windSpeedTextView = findViewById(R.id.windSpeedTextView)
        loadingProgressBar = findViewById(R.id.loadingProgressBar)
    }

    private fun fetchWeather(city: String) {
        loadingProgressBar.visibility = ProgressBar.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = "$BASE_URL?q=$city&appid=$API_KEY&units=metric"
                val response = URL(url).readText()
                val jsonObject = JSONObject(response)

                val main = jsonObject.getJSONObject("main")
                val weather = jsonObject.getJSONArray("weather").getJSONObject(0)
                val wind = jsonObject.getJSONObject("wind")

                val temperature = main.getDouble("temp")
                val condition = weather.getString("main")
                val humidity = main.getInt("humidity")
                val windSpeed = wind.getDouble("speed")
                val cityName = jsonObject.getString("name")

                runOnUiThread {
                    loadingProgressBar.visibility = ProgressBar.GONE
                    temperatureTextView.text = "${temperature.toInt()}°C"
                    conditionTextView.text = condition
                    cityNameTextView.text = cityName
                    humidityTextView.text = "Humidity: $humidity%"
                    windSpeedTextView.text = "Wind Speed: ${windSpeed.toInt()} m/s"
                    Toast.makeText(this@MainActivity, "Weather loaded successfully", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    loadingProgressBar.visibility = ProgressBar.GONE
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}