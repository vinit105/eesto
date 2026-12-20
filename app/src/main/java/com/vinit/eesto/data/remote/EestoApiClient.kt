package com.vinit.eesto.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight HTTP client for the Eesto backend hosted on Render.
 * Includes cold-start wake-up retry logic since Render free tier sleeps when idle.
 */
class EestoApiClient(
    private val baseUrl: String = "https://eesto-backend.onrender.com"
) {
    suspend fun wakeUpServer(
        maxAttempts: Int = 3,
        delayMs: Long = 2500L
    ): Result<String> = withContext(Dispatchers.IO) {
        var lastError: Throwable? = null
        repeat(maxAttempts) { attempt ->
            try {
                val url = URL("$baseUrl/swagger/index.html")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 15_000
                    setRequestProperty("Accept", "text/html,application/json")
                }
                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..499) {
                    return@withContext Result.success("Online (HTTP $code)")
                }
                lastError = IllegalStateException("Server responded HTTP $code")
            } catch (e: Exception) {
                lastError = e
            }
            if (attempt < maxAttempts - 1) {
                delay(delayMs)
            }
        }
        Result.failure(lastError ?: IllegalStateException("Unable to reach server"))
    }
}

