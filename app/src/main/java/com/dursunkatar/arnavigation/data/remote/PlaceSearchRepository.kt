package com.dursunkatar.arnavigation.data.remote

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaceSearchRepository @Inject constructor() {

    private val gson = Gson()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun searchPlaces(query: String): Result<List<NominatimResult>> {
        return withContext(Dispatchers.IO) {
            try {
                val encodedQuery = URLEncoder.encode(query, "UTF-8")
                val url = "https://nominatim.openstreetmap.org/search" +
                    "?q=$encodedQuery&format=json&limit=7&accept-language=tr,en"

                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "ArNavigasyon/1.0 (Android; github.com/arnavigasyon)")
                    .build()

                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    val err = "HTTP ${response.code}: ${response.message}"
                    Log.e(TAG, err)
                    lastError = err
                    return@withContext Result.failure(Exception(err))
                }

                val body = response.body?.string() ?: "[]"
                val listType = object : TypeToken<List<NominatimResult>>() {}.type
                val results: List<NominatimResult> = gson.fromJson(body, listType)
                Result.success(results)

            } catch (e: Exception) {
                val errorText = buildString {
                    appendLine("Exception class: ${e.javaClass.name}")
                    appendLine("Message: ${e.message}")
                    appendLine("Cause: ${e.cause}")
                    appendLine("Stack trace:")
                    appendLine(e.stackTraceToString())
                }
                Log.e(TAG, "Place search failed\n$errorText", e)
                lastError = errorText
                Result.failure(e)
            }
        }
    }

    companion object {
        private const val TAG = "PlaceSearch"

        /** Stores the full error text of the last failed search for file logging in the UI layer. */
        var lastError: String = ""
    }
}
