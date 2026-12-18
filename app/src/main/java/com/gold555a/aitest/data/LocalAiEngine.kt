package com.gold555a.aitest.data

import android.content.Context
import android.net.Uri
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

class LocalAiEngine(context: Context) {
    private val appContext = context.applicationContext
    private val modelFile = File(appContext.filesDir, "local-model.task")
    private val mutex = Mutex()
    private var inference: LlmInference? = null

    val isModelInstalled: Boolean
        get() = modelFile.isFile && modelFile.length() > 0

    suspend fun installModel(uri: Uri) = withContext(Dispatchers.IO) {
        mutex.withLock {
            inference?.close()
            inference = null

            val temporaryFile = File(appContext.filesDir, "local-model.task.part")
            try {
                val input = appContext.contentResolver.openInputStream(uri)
                    ?: throw IOException("Не удалось открыть выбранный файл.")
                input.use { source ->
                    temporaryFile.outputStream().use { destination ->
                        source.copyTo(destination)
                    }
                }
                if (temporaryFile.length() == 0L) {
                    throw IOException("Выбранный файл пуст.")
                }
                Files.move(
                    temporaryFile.toPath(),
                    modelFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
                )
            } catch (error: Exception) {
                temporaryFile.delete()
                throw error
            }
        }
    }

    suspend fun generate(prompt: String): String = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!isModelInstalled) {
                throw IOException("Сначала скачайте и выберите файл модели .task.")
            }
            val engine = inference ?: createInference().also { inference = it }
            engine.generateResponse(prompt).trim().ifBlank {
                "Локальная модель вернула пустой ответ."
            }
        }
    }

    private fun createInference(): LlmInference {
        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelFile.absolutePath)
            .setMaxTokens(512)
            .build()
        return LlmInference.createFromOptions(appContext, options)
    }
}
