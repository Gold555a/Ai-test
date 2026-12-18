package com.gold555a.aitest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.gold555a.aitest.data.AppDatabase
import com.gold555a.aitest.data.ChatMessage
import com.gold555a.aitest.data.ChatRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = ChatRepository(this, AppDatabase.get(this).chatMessageDao())
        setContent {
            MaterialTheme {
                val vm: ChatViewModel = viewModel(factory = ChatViewModel.factory(repository))
                ChatScreen(vm)
            }
        }
    }
}

class ChatViewModel(private val repository: ChatRepository) : ViewModel() {
    val messages = repository.messages
    val modelReady = repository.modelReady
    val modelStatus = repository.modelStatus

    fun send(text: String) = viewModelScope.launch { repository.send(text) }
    fun installModel(uri: android.net.Uri) = viewModelScope.launch { repository.installModel(uri) }

    companion object {
        fun factory(repository: ChatRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = ChatViewModel(repository) as T
        }
    }
}

@androidx.compose.runtime.Composable
private fun ChatScreen(viewModel: ChatViewModel) {
    val messages by viewModel.messages.collectAsState(initial = emptyList())
    val modelReady by viewModel.modelReady.collectAsState()
    val modelStatus by viewModel.modelStatus.collectAsState()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val uriHandler = LocalUriHandler.current
    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::installModel)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("AI Test", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Локальный AI работает на устройстве. API-ключ и IP-адрес не нужны.",
                style = MaterialTheme.typography.bodySmall
            )
            if (!modelReady) {
                Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Скачайте Gemma 3 1B (~555 МБ), затем выберите файл. " +
                                "Нужно около 1,1 ГБ свободного места. После установки интернет не нужен."
                        )
                        TextButton(onClick = {
                            uriHandler.openUri(
                                "https://huggingface.co/litert-community/gemma-3-1b-it/resolve/main/gemma-3-1b-it-int4.task"
                            )
                        }) {
                            Text("Скачать модель Gemma 3 1B (~555 МБ)")
                        }
                        OutlinedButton(onClick = { modelPicker.launch(arrayOf("*/*")) }) {
                            Text("Выбрать файл .task")
                        }
                        if (modelStatus.isNotBlank()) {
                            Text(modelStatus, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                Text(
                    modelStatus.ifBlank { "Модель установлена. Запросы обрабатываются на устройстве." },
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(onClick = { modelPicker.launch(arrayOf("*/*")) }) {
                    Text("Заменить модель")
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { message -> MessageCard(message) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f).padding(12.dp),
                    decorationBox = { inner ->
                        if (input.isEmpty()) Text("Сообщение…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        inner()
                    }
                )
                Button(onClick = {
                    val submitted = input.trim()
                    if (submitted.isNotEmpty()) {
                        input = ""
                        viewModel.send(submitted)
                    }
                }, enabled = input.isNotBlank()) { Text("Отправить") }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "История чата сохраняется только на устройстве.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun MessageCard(message: ChatMessage) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(if (message.role == "user") "Вы" else "AI", style = MaterialTheme.typography.labelMedium)
            Text(message.content, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
