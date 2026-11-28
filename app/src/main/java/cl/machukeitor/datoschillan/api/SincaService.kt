package cl.machukeitor.datoschillan.api

import cl.machukeitor.datoschillan.BuildConfig
import cl.machukeitor.datoschillan.model.Station
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface SincaApi {
    @GET("index.php/json/listadomapa2k19/")
    suspend fun getEstaciones(): List<Station>
}

object SincaService {

    private const val BASE_URL = "https://sinca.mma.gob.cl/"

    private val client = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
            }
        }
        .build()

    val api: SincaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SincaApi::class.java)
    }
}
