package com.gold555a.aitest.data

import com.gold555a.aitest.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class ChatRepository(private val dao: ChatMessageDao) {
    val messages = dao.observeAll()

    private val http = OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun send(text: String) = withContext(Dispatchers.IO) {
        val cleanText = text.trim()
        require(cleanText.isNotEmpty()) { "Сообщение пустое" }
        dao.insert(ChatMessage(role = "user", content = cleanText))

        val endpoint = BuildConfig.AI_PROXY_URL.trim()
        if (endpoint.isBlank()) {
            dao.insert(ChatMessage(role = "assistant", content = "Настройте AI_PROXY_URL — адрес вашего серверного прокси. API-ключ OpenAI не следует помещать в APK."))
            return@withContext
        }

        try {
            val history = dao.getAll()
            val bodyMessages = JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", "You are a helpful Android QA assistant. Only recommend diagnostic actions explicitly authorized by the user. Never claim to have executed device actions unless a tool result confirms it."))
                history.forEach { message ->
                    put(JSONObject().put("role", message.role).put("content", message.content))
                }
            }
            val payload = JSONObject()
                .put("model", "gpt-4o-mini")
                .put("messages", bodyMessages)
                .put("temperature", 0.2)

            val request = Request.Builder()
                .url(endpoint)
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .header("Accept", "application/json")
                .build()
            http.newCall(request).execute().use { response ->
                val responseText = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("AI-сервер вернул HTTP ${response.code}")
                val answer = JSONObject(responseText)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .optString("content")
                    .ifBlank { "Сервер вернул пустой ответ." }
                dao.insert(ChatMessage(role = "assistant", content = answer))
            }
        } catch (error: Exception) {
            dao.insert(ChatMessage(role = "assistant", content = "Не удалось получить ответ: ${error.message ?: "ошибка соединения"}"))
        }
    }
}
