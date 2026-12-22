package com.example.data.network

import android.net.Uri
import com.example.data.model.CurrencyRatesInfo
import com.example.data.model.RegionOption
import com.example.data.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class WeatherRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun fetchRegionWeather(region: RegionOption = RegionOption.GERMANY): WeatherInfo =
        withContext(Dispatchers.IO) {
            val unitParam = if (region.useFahrenheit) "&temperature_unit=fahrenheit" else ""
            val unitSymbol = if (region.useFahrenheit) "°F" else "°C"
            val tzEncoded = Uri.encode(region.timezone)
            val url =
                "https://api.open-meteo.com/v1/forecast?latitude=${region.latitude}&longitude=${region.longitude}" +
                    "&current=temperature_2m,weather_code,wind_speed_10m" +
                    "&daily=temperature_2m_max,temperature_2m_min$unitParam&timezone=$tzEncoded&forecast_days=1"
            try {
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext WeatherInfo(
                            city = region.cityName,
                            unitSymbol = unitSymbol,
                            conditionLabel = "Нет связи с метеосервисом",
                            isLoading = false,
                            isError = true
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val current = json.getJSONObject("current")
                    val temp = current.getDouble("temperature_2m").roundToInt()
                    val code = current.getInt("weather_code")
                    val wind = current.getDouble("wind_speed_10m").roundToInt()

                    val daily = json.optJSONObject("daily")
                    val maxTemp = daily?.optJSONArray("temperature_2m_max")?.optDouble(0)?.roundToInt()
                    val minTemp = daily?.optJSONArray("temperature_2m_min")?.optDouble(0)?.roundToInt()

                    WeatherInfo(
                        city = region.cityName,
                        temperatureC = temp,
                        minTempC = minTemp,
                        maxTempC = maxTemp,
                        windKmh = wind,
                        unitSymbol = unitSymbol,
                        weatherCode = code,
                        conditionLabel = wmoCodeToRussian(code),
                        isLoading = false,
                        isError = false
                    )
                }
            } catch (_: Exception) {
                WeatherInfo(
                    city = region.cityName,
                    unitSymbol = unitSymbol,
                    conditionLabel = "Офлайн — проверьте сеть",
                    isLoading = false,
                    isError = true
                )
            }
        }

    suspend fun fetchCurrencyRates(): CurrencyRatesInfo = withContext(Dispatchers.IO) {
        val map = mutableMapOf<String, Double>(
            "EUR" to 1.0,
            "USD" to 1.08,
            "RUB" to 105.4,
            "KZT" to 536.2,
            "TRY" to 37.8,
            "CNY" to 7.86,
            "UZS" to 13850.0,
            "JPY" to 165.4,
            "GBP" to 0.84,
            "BTC" to 0.0000108,
            "TON" to 0.175
        )
        var fiatLive = false
        var cryptoLive = false

        runCatching {
            val request = Request.Builder().url("https://open.er-api.com/v6/latest/EUR").build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    val ratesObj = JSONObject(body).optJSONObject("rates")
                    if (ratesObj != null) {
                        listOf("USD", "RUB", "KZT", "TRY", "CNY", "UZS", "JPY", "GBP", "AED", "KRW", "PLN", "INR", "BRL").forEach { code ->
                            val v = ratesObj.optDouble(code, Double.NaN)
                            if (!v.isNaN() && v > 0.0) map[code] = v
                        }
                        fiatLive = true
                    }
                }
            }
        }

        runCatching {
            val cryptoReq = Request.Builder()
                .url("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,the-open-network&vs_currencies=eur")
                .header("User-Agent", "ORETMBrowser/3.5")
                .build()
            client.newCall(cryptoReq).execute().use { response ->
                if (response.isSuccessful) {
                    val json = JSONObject(response.body?.string().orEmpty())
                    val btcEur = json.optJSONObject("bitcoin")?.optDouble("eur", Double.NaN) ?: Double.NaN
                    val tonEur = json.optJSONObject("the-open-network")?.optDouble("eur", Double.NaN) ?: Double.NaN
                    if (!btcEur.isNaN() && btcEur > 0.0) {
                        map["BTC"] = 1.0 / btcEur
                        cryptoLive = true
                    }
                    if (!tonEur.isNaN() && tonEur > 0.0) {
                        map["TON"] = 1.0 / tonEur
                        cryptoLive = true
                    }
                }
            }
        }

        val label = when {
            fiatLive && cryptoLive -> "Живой курс валют и крипты к 1 EUR"
            fiatLive -> "Живой курс валют к 1 EUR (крипто — справочно)"
            else -> "Офлайн — справочный курс EUR и крипты"
        }
        CurrencyRatesInfo(
            baseCode = "EUR",
            rates = map,
            statusLabel = label,
            isLoading = false
        )
    }

    private fun wmoCodeToRussian(code: Int): String = when (code) {
        0 -> "Ясно"
        1, 2 -> "Малооблачно"
        3 -> "Пасмурно"
        45, 48 -> "Туман"
        51, 53, 55, 56, 57 -> "Морось"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Дождь"
        71, 73, 75, 77, 85, 86 -> "Снег"
        95, 96, 99 -> "Гроза"
        else -> "Переменная облачность"
    }
}
