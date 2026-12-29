package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemoteBookDto(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleAr: String? = null,
    val subjectBn: String,
    val subjectEn: String,
    val category: String,
    val classLevel: Int,
    val academicYear: Int,
    val language: String,
    val fileSizeMb: Double,
    val pageCount: Int,
    val isPublished: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class SignedPdfUrlResponse(
    val bookId: String,
    val signedCdnUrl: String,
    val expiresAtEpochSeconds: Long,
    val sha256Checksum: String? = null,
)

@JsonClass(generateAdapter = true)
data class AdminBookUpsertRequest(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subjectBn: String,
    val subjectEn: String,
    val category: String,
    val classLevel: Int,
    val academicYear: Int,
    val language: String,
    val isPublished: Boolean,
)

/**
 * Student-facing Retrofit interface:
 * Android App -> Backend API -> Temporary Signed CDN URL -> Secure PDF Stream/Download.
 */
interface PoraApiService {
    @GET("api/v1/textbooks")
    suspend fun getPublishedBooks(
        @Query("academicYear") academicYear: Int = 2027,
        @Query("category") category: String? = null,
    ): Response<List<RemoteBookDto>>

    @GET("api/v1/textbooks/{bookId}/signed-url")
    suspend fun getTemporaryPdfUrl(
        @Path("bookId") bookId: String,
        @Query("mode") mode: String = "stream", // "stream" or "download"
    ): Response<SignedPdfUrlResponse>

    @Streaming
    @GET
    suspend fun downloadPdfFromSignedCdn(@Url signedCdnUrl: String): Response<ResponseBody>
}

/**
 * Segregated Admin API contract for authorized backend administration.
 * Never exposed in student UI screens.
 */
interface PoraAdminApiContract {
    @POST("api/v1/admin/textbooks")
    suspend fun upsertTextbook(
        @Header("Authorization") bearerAdminJwt: String,
        @Body request: AdminBookUpsertRequest,
    ): Response<RemoteBookDto>

    @POST("api/v1/admin/textbooks/{bookId}/publish")
    suspend fun setPublishStatus(
        @Header("Authorization") bearerAdminJwt: String,
        @Path("bookId") bookId: String,
        @Query("published") published: Boolean,
    ): Response<Unit>
}

object BackendNetworkFactory {
    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val okHttpClient: OkHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logger)
            .build()
    }

    fun isValidHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true) && trimmed.length > 10
    }

    fun createApiService(baseUrl: String): PoraApiService? {
        if (!isValidHttpsUrl(baseUrl)) return null
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return try {
            Retrofit.Builder()
                .baseUrl(normalized)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(PoraApiService::class.java)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
