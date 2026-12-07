package com.gold555a.aitest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
        val repository = ChatRepository(AppDatabase.get(this).chatMessageDao())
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
    fun send(text: String) = viewModelScope.launch { repository.send(text) }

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
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("AI Test", style = MaterialTheme.typography.headlineMedium)
            Text("История чата сохраняется локально на устройстве.", style = MaterialTheme.typography.bodySmall)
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
