package com.gold555a.aitest.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ChatRepository(context: Context, private val dao: ChatMessageDao) {
    val messages = dao.observeAll()

    private val engine = LocalAiEngine(context)
    private val _modelReady = MutableStateFlow(engine.isModelInstalled)
    val modelReady = _modelReady.asStateFlow()
    private val _modelStatus = MutableStateFlow("")
    val modelStatus = _modelStatus.asStateFlow()

    suspend fun installModel(uri: Uri) {
        _modelStatus.value = "Сохраняю модель в память приложения…"
        try {
            engine.installModel(uri)
            _modelReady.value = true
            _modelStatus.value = "Модель установлена. Интернет больше не нужен."
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            _modelStatus.value = "Не удалось установить модель: ${error.message ?: "ошибка чтения файла"}"
        }
    }

    suspend fun send(text: String) = withContext(Dispatchers.IO) {
        val cleanText = text.trim()
        require(cleanText.isNotEmpty()) { "Сообщение пустое" }
        dao.insert(ChatMessage(role = "user", content = cleanText))

        if (!engine.isModelInstalled) {
            dao.insert(
                ChatMessage(
                    role = "assistant",
                    content = "Чтобы отвечать без сервера, сначала скачайте и выберите файл модели .task."
                )
            )
            return@withContext
        }

        try {
            val history = dao.getAll()
            val prompt = buildString {
                appendLine("You are a helpful assistant. Answer clearly and concisely.")
                history.takeLast(20).forEach { message ->
                    append(if (message.role == "user") "User: " else "Assistant: ")
                    appendLine(message.content)
                }
                append("Assistant:")
            }
            dao.insert(ChatMessage(role = "assistant", content = engine.generate(prompt)))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            dao.insert(
                ChatMessage(
                    role = "assistant",
                    content = "Не удалось запустить локальную модель: ${error.message ?: "неизвестная ошибка"}"
                )
            )
        }
    }
}
