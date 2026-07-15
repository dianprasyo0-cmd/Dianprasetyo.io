package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val role: String? = null,
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiService {
    suspend fun generatePromoCopy(
        title: String,
        price: String,
        promoTag: String,
        description: String,
        shopeeLink: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Konfigurasi API Key Gemini belum lengkap. Silakan masukkan GEMINI_API_KEY di panel Secrets AI Studio Anda."
        }

        val promptText = """
            Tulis postingan promosi media sosial (WhatsApp Status, Instagram, atau Telegram) yang menarik, santai, dan persuasif untuk mempromosikan produk berikut dari Shopee.
            
            Informasi Produk:
            - Nama Produk: $title
            - Harga: Rp $price
            ${if (promoTag.isNotEmpty()) "- Tag Promo: $promoTag" else ""}
            - Deskripsi Produk: $description
            - Link Pembelian Shopee: $shopeeLink
            
            Gaya Penulisan:
            1. Gunakan bahasa Indonesia yang santai, interaktif, menarik, dan menggunakan tren masa kini (tapi sopan).
            2. Tambahkan emoji yang relevan dan menarik di beberapa bagian tulisan untuk meningkatkan daya tarik visual.
            3. Berikan alasan mengapa pembaca HARUS membeli produk ini sekarang (misal: penawaran terbatas, kualitas premium, dll.).
            4. Tulis dengan struktur yang rapi: Headline yang bikin penasaran, beberapa poin keunggulan utama produk, CTA yang jelas, dan link Shopee tersebut.
            5. Tambahkan hashtag yang relevan seperti #ShopeePromo #ShopeeAffiliate di bagian bawah.
            
            Pastikan link Shopee ditulis dengan jelas di akhir sebagai Call to Action!
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = promptText)))),
            systemInstruction = Content(parts = listOf(Part(text = "Anda adalah seorang Copywriter profesional Indonesia yang ahli dalam pemasaran digital dan afiliasi Shopee.")))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Gagal menghasilkan konten promosi. Silakan coba lagi."
        } catch (e: Exception) {
            "Gagal menghubungi server AI: ${e.localizedMessage ?: e.message}"
        }
    }
    
    suspend fun chatWithAssistant(
        history: List<Content>,
        message: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Konfigurasi API Key Gemini belum lengkap. Silakan masukkan GEMINI_API_KEY di panel Secrets AI Studio Anda."
        }
        
        val contents = history + Content(role = "user", parts = listOf(Part(text = message)))
        
        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = Content(parts = listOf(Part(text = "Anda adalah Asisten Belanja Pintar untuk aplikasi 'Promo Shopee'. Bantu pengguna memberikan rekomendasi belanja, membandingkan produk, atau menjawab pertanyaan terkait barang-barang di aplikasi 'Promo Shopee' secara ramah, informatif, dan solutif.")))
        )
        
        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Asisten tidak merespon. Silakan coba lagi."
        } catch (e: Exception) {
            "Kesalahan koneksi AI: ${e.localizedMessage ?: e.message}"
        }
    }
}
