package cl.machukeitor.datoschillan.api

import cl.machukeitor.datoschillan.BuildConfig
import cl.machukeitor.datoschillan.model.ClimaResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {
    @GET("v1/forecast")
    suspend fun getClimaChillan(
        @Query("latitude") lat: Double = -36.6063,
        @Query("longitude") lng: Double = -72.1030,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,apparent_temperature,precipitation,pressure_msl,wind_direction_10m,uv_index,is_day",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,uv_index_max",
        @Query("forecast_days") dias: Int = 7,
        @Query("timezone") timezone: String = "auto",
        @Query("language") language: String = "es"
    ): ClimaResponse
}

object ClimaService {

    private const val BASE_URL = "https://api.open-meteo.com/"

    private val client = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
            }
        }
        .build()

    val api: ClimaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApi::class.java)
    }
}
