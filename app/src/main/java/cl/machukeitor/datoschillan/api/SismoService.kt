package cl.machukeitor.datoschillan.api

import cl.machukeitor.datoschillan.BuildConfig
import cl.machukeitor.datoschillan.model.Sismo
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface SismoApi {
    @GET("general/public/sismos")
    suspend fun getSismos(): List<Sismo>
}

object SismoService {

    private const val BASE_URL = "https://api.gael.cloud/"

    private val client = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
            }
        }
        .build()

    val api: SismoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SismoApi::class.java)
    }
}
