package com.example.openweights

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.openweights.model.AgentDefinition
import com.example.openweights.model.Capability
import com.example.openweights.model.ChatThread
import com.example.openweights.model.ModelSpec
import com.example.openweights.ui.MainViewModel
import com.example.openweights.ui.UiState
import com.example.openweights.worker.ListingMonitorWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                AppScreen(
                    state = state,
                    onDownload = vm::markModelDownloaded,
                    onAddAgent = vm::addAgent,
                    onDeleteAgent = vm::deleteAgent,
                    onAddChat = vm::addChat,
                    onDeleteChat = vm::deleteChat,
                    onSendMessage = vm::sendMessage,
                    onScheduleAgent = { scheduleAgent(it) }
                )
            }
        }
    }

    private fun scheduleAgent(agent: AgentDefinition) {
        val request = PeriodicWorkRequestBuilder<ListingMonitorWorker>(15, TimeUnit.MINUTES)
            .setInputData(
                Data.Builder()
                    .putString(ListingMonitorWorker.KEY_QUERY_URL, agent.queryUrl)
                    .putString(ListingMonitorWorker.KEY_KEYWORD, agent.name)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "agent_${agent.id}",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreen(
    state: UiState,
    onDownload: (String) -> Unit,
    onAddAgent: (String, String, String) -> Unit,
    onDeleteAgent: (String) -> Unit,
    onAddChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onScheduleAgent: (AgentDefinition) -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val tabs = listOf("Models", "Chat", "Agents")

    Scaffold { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { i, t ->
                    Tab(selected = i == tab, onClick = { tab = i }, text = { Text(t) })
                }
            }
            when (tab) {
                0 -> ModelsTab(state, onDownload)
                1 -> ChatTab(state.chats, onAddChat, onDeleteChat, onSendMessage)
                2 -> AgentsTab(state.agents, onAddAgent, onDeleteAgent, onScheduleAgent)
            }
        }
    }
}

@Composable
private fun ModelsTab(state: UiState, onDownload: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Hardware profile", style = MaterialTheme.typography.titleMedium)
            val hw = state.hardwareProfile
            Text("RAM: ${hw?.totalRamGb ?: "?"} GB | ABI: ${hw?.abi ?: "?"} | Free storage: ${hw?.storageFreeGb ?: "?"} GB")
        }
        item {
            Text("Recommended models for this phone", style = MaterialTheme.typography.titleMedium)
        }
        items(state.recommendedModels) { model ->
            ModelCard(model, downloaded = state.downloadedModelIds.contains(model.id), onDownload = onDownload)
        }
    }
}

@Composable
private fun ModelCard(model: ModelSpec, downloaded: Boolean, onDownload: (String) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(model.name, style = MaterialTheme.typography.titleMedium)
            Text(model.description)
            Text("Metrics: MMLU ${model.metrics.mmlu ?: "n/a"}, GPQA ${model.metrics.gpqa ?: "n/a"}, GSM8K ${model.metrics.gsm8k ?: "n/a"}, Context ${model.metrics.contextWindow}")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                model.capabilities.forEach { cap -> AssistChip(onClick = {}, label = { Text(cap.name) }) }
            }
            Text("Strengths: ${model.strengths.joinToString()}")
            Text("Weaknesses: ${model.weaknesses.joinToString()}")
            Text("Download: ${model.ggufUrl}")
            Button(onClick = { onDownload(model.id) }, enabled = !downloaded) {
                Text(if (downloaded) "Downloaded" else "Mark Downloaded")
            }
        }
    }
}

@Composable
private fun ChatTab(
    chats: List<ChatThread>,
    onAddChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onSendMessage: (String, String) -> Unit
) {
    var selectedId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("New chat") }
    var input by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Chat title") })
            Button(onClick = { onAddChat(title) }) { Text("Create") }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(chats) { chat ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(8.dp)) {
                        Button(onClick = { selectedId = chat.id }) { Text(chat.title) }
                        chat.messages.takeLast(4).forEach { msg -> Text("${msg.role}: ${msg.content}") }
                        Button(onClick = { onDeleteChat(chat.id) }) { Text("Delete") }
                    }
                }
            }
        }
        selectedId?.let { active ->
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = input,
                onValueChange = { input = it },
                label = { Text("Message") }
            )
            Button(onClick = {
                onSendMessage(active, input)
                input = ""
            }) { Text("Send") }
        }
    }
}

@Composable
private fun AgentsTab(
    agents: List<AgentDefinition>,
    onAddAgent: (String, String, String) -> Unit,
    onDeleteAgent: (String) -> Unit,
    onScheduleAgent: (AgentDefinition) -> Unit
) {
    var name by remember { mutableStateOf("kids bike adelaide") }
    var prompt by remember {
        mutableStateOf("Monitor Gumtree for new listings of kids bike in Adelaide and send an Android notification with link.")
    }
    var queryUrl by remember {
        mutableStateOf("https://www.gumtree.com.au/s-bicycles/adelaide/kids+bike/k0c18560l3006878")
    }

    LaunchedEffect(agents.size) {
        agents.lastOrNull()?.let(onScheduleAgent)
    }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Agentic tasks (background)", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Agent name / keyword") })
        OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Prompt") })
        OutlinedTextField(value = queryUrl, onValueChange = { queryUrl = it }, label = { Text("Search URL") })
        Button(onClick = { onAddAgent(name, prompt, queryUrl) }) { Text("Save + run") }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(agents) { agent ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(8.dp)) {
                        Text(agent.name, style = MaterialTheme.typography.titleMedium)
                        Text(agent.prompt)
                        Text(agent.queryUrl)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onScheduleAgent(agent) }) { Text("Run") }
                            Button(onClick = { onDeleteAgent(agent.id) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}
