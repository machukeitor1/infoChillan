package cl.machukeitor.datoschillan.api

import cl.machukeitor.datoschillan.BuildConfig
import cl.machukeitor.datoschillan.model.Farmacia
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface FarmaciaApi {
    @GET("farmacia_v2/WS/getLocalesTurnos.php")
    suspend fun getLocalesTurnos(): List<Farmacia>
}

object FarmaciaService {

    private const val BASE_URL = "https://midas.minsal.cl/"

    private val client = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
            }
        }
        .build()

    val api: FarmaciaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FarmaciaApi::class.java)
    }
}
