package com.example.ui

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object WhatsAppService {
    private const val TAG = "WhatsAppService"
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun sendNotification(
        apiUrl: String,
        apiToken: String,
        phoneNumber: String,
        message: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (phoneNumber.isBlank()) {
                return@withContext Result.failure(Exception("Número do WhatsApp não configurado."))
            }

            // Sanitize phone number (keep only digits)
            val cleanPhone = phoneNumber.replace("[^0-9]".toRegex(), "")
            val url = if (apiUrl.isBlank()) {
                "https://api.evolution-api.com/v1/messages/send"
            } else {
                apiUrl
            }

            // Create JSON Body supporting common formats:
            // 1. { "number": "...", "text": "..." } (Evolution API)
            // 2. { "to": "...", "message": "..." } (Z-API / Generic)
            val json = JSONObject().apply {
                put("number", cleanPhone)
                put("to", cleanPhone)
                put("text", message)
                put("message", message)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = json.toString().toRequestBody(mediaType)

            // Build request with common headers:
            // - apikey (Evolution API)
            // - Authorization: Bearer <token> (Cloud API / standard)
            // - x-api-key (Generic)
            val requestBuilder = Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                
            if (apiToken.isNotBlank()) {
                requestBuilder.addHeader("apikey", apiToken)
                requestBuilder.addHeader("Authorization", "Bearer $apiToken")
                requestBuilder.addHeader("x-api-key", apiToken)
            }

            val request = requestBuilder.build()
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    Log.d(TAG, "Notification sent successfully: $responseBody")
                    Result.success(responseBody)
                } else {
                    Log.e(TAG, "Failed to send notification. Code: ${response.code}, Body: $responseBody")
                    Result.failure(Exception("HTTP ${response.code}: $responseBody"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception sending WhatsApp notification: ${e.message}", e)
            Result.failure(e)
        }
    }
}
