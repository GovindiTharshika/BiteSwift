package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Gets personalized food recommendations based on dietary preferences and craving keywords.
     */
    suspend fun getPersonalizedRecommendations(
        dietaryType: String, // Vegan, Spicy, Gluten-Free, Organic, Keto, Halal, None
        cravingKeyword: String, // Sweet, savory, light, heavy, cheese, spices
        currentAddress: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder!")
            return@withContext "To use active AI Recommendations, please securely input your GEMINI_API_KEY in the Secrets Panel in AI Studio."
        }

        val promptText = """
            You are BiteSwift's Premium AI Recommendation Chef, an expert in culinary matching.
            Generate a personalized food recommendation report for a user who:
            1. Preference / Allergy: $dietaryType
            2. Cravings / Focus: $cravingKeyword
            3. Current Location: $currentAddress

            Give a short, friendly, enthusiastic introduction (max 2 sentences).
            Then, list exactly 3 creative dish recommendations. Format each dish as:
            🍳 *Dish Name*
               - Description highlighting how it matches $dietaryType and $cravingKeyword.
               - Suggested pairing.

            Keep the response highly polished, professional, concise, and appetizing. Do not exceed 180 words.
        """.trimIndent()

        try {
            // Build Gemini request body
            val requestBodyJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val partsArray = JSONArray().apply {
                        put(JSONObject().put("text", promptText))
                    }
                    put(JSONObject().put("parts", partsArray))
                }
                put("contents", contentsArray)
                
                // Add system instructions for formatting
                val sysInstructionPart = JSONObject().put("text", "You are an elite food delivery advisor. Deliver elegant markdown responses.")
                val sysInstructionContent = JSONObject().put("parts", JSONArray().put(sysInstructionPart))
                put("systemInstruction", sysInstructionContent)
            }

            val requestBodyString = requestBodyJson.toString()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyString.toRequestBody(mediaType)

            val requestUrl = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(requestUrl)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "Unknown error"
                Log.e(TAG, "Failed request: ${response.code} -> $errorBody")
                return@withContext "Chef is currently cooking up another request. Please try again soon."
            }

            val responseBody = response.body?.string()
            if (responseBody.isNullOrEmpty()) {
                return@withContext "Chef came back empty handed! Please retry in a moment."
            }

            // Parse response
            val root = JSONObject(responseBody)
            val candidates = root.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val textPart = parts?.optJSONObject(0)
            val output = textPart?.optString("text")

            if (output.isNullOrEmpty()) {
                return@withContext "Chef ran out of ingredients! Perfect recommendation is on its way."
            }

            output
        } catch (e: Exception) {
            Log.e(TAG, "Error invoking Gemini:", e)
            "Could not connect with Chef. Error: ${e.localizedMessage ?: "No connection"}"
        }
    }
}
