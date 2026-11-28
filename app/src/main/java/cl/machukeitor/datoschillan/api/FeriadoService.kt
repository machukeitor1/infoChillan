package cl.machukeitor.datoschillan.api

import cl.machukeitor.datoschillan.BuildConfig
import cl.machukeitor.datoschillan.model.FeriadosResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface FeriadoApi {
    @GET("holidays/{anio}.json")
    suspend fun delAnio(@Path("anio") anio: Int): FeriadosResponse
}

object FeriadoService {

    private const val BASE_URL = "https://api.boostr.cl/"

    private val client = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
            }
        }
        .build()

    val api: FeriadoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadoApi::class.java)
    }
}
