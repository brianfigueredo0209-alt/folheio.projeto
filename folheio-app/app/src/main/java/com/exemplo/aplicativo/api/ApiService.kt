package com.exemplo.aplicativo.api

import com.exemplo.aplicativo.BuildConfig
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Endereço da API Folheio (Spring Boot). Vem do build.gradle.kts (folheioApiUrl).
// No emulador, 10.0.2.2 = o localhost do seu PC.
val BASE_URL: String = BuildConfig.API_URL

/** Livro no formato da API (rotas /books). */
data class LivroApi(
    val id: String? = null,
    val titulo: String,
    val autor: String,
    val genero: String? = null,
    val descricao: String? = null,
    val usuarioId: String? = null,
    val disponivel: Boolean = true,
    val criadoEm: String? = null
)

interface ApiService {
    @GET("health")
    suspend fun health(): Map<String, String>

    // GET /books ou /books?q=texto
    @GET("books")
    suspend fun listarLivros(@Query("q") busca: String? = null): List<LivroApi>

    @GET("books/{id}")
    suspend fun buscarLivro(@Path("id") id: String): LivroApi

    @POST("books")
    suspend fun publicarLivro(@Body livro: LivroApi): LivroApi
}

object Api {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            }
        }
        .build()

    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
