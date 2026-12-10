package dev.stmikplk.myweather

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface BmkgApiService {
    @GET("publik/prakiraan-cuaca")
    suspend fun getPrakiraanCuaca(
        @Query("adm4") kodeAdm4: String
    ): Response<BmkgCuacaResponse>
}

object BmkgClient {
    private const val BASE_URL = "https://api.bmkg.go.id/"

    // 1. Konfigurasi interceptor untuk mencetak header & isi JSON ke Logcat
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // 2. Pasang interceptor ke OkHttpClient
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // 3. Hubungkan okHttpClient ke Retrofit via .client()
    val instance: BmkgApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BmkgApiService::class.java)
    }
}