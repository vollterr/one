package com.example.openweights.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.openweights.data.HardwareAssessor
import com.example.openweights.data.LocalStore
import com.example.openweights.data.ModelCatalog
import com.example.openweights.model.AgentDefinition
import com.example.openweights.model.ChatMessage
import com.example.openweights.model.ChatThread
import com.example.openweights.model.HardwareProfile
import com.example.openweights.model.ModelSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.UUID

data class UiState(
    val hardwareProfile: HardwareProfile? = null,
    val recommendedModels: List<ModelSpec> = emptyList(),
    val downloadedModelIds: List<String> = emptyList(),
    val agents: List<AgentDefinition> = emptyList(),
    val chats: List<ChatThread> = emptyList()
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val assessor = HardwareAssessor(app)
    private val store = LocalStore(app)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refreshHardware()
        viewModelScope.launch {
            combine(store.downloadedModelsFlow(), store.agentsFlow(), store.chatsFlow()) { downloaded, agents, chats ->
                Triple(downloaded, agents, chats)
            }.collect { (downloaded, agents, chats) ->
                _state.value = _state.value.copy(
                    downloadedModelIds = downloaded,
                    agents = agents,
                    chats = chats
                )
            }
        }
    }

    fun refreshHardware() {
        val profile = assessor.getHardwareProfile()
        _state.value = _state.value.copy(
            hardwareProfile = profile,
            recommendedModels = assessor.recommend(profile, ModelCatalog.models)
        )
    }

    fun markModelDownloaded(modelId: String) {
        viewModelScope.launch {
            val next = (_state.value.downloadedModelIds + modelId).distinct()
            store.saveDownloaded(next)
        }
    }

    fun addAgent(name: String, prompt: String, queryUrl: String) {
        viewModelScope.launch {
            val agents = _state.value.agents + AgentDefinition(
                id = UUID.randomUUID().toString(),
                name = name,
                prompt = prompt,
                queryUrl = queryUrl
            )
            store.saveAgents(agents)
        }
    }

    fun deleteAgent(agentId: String) {
        viewModelScope.launch { store.saveAgents(_state.value.agents.filterNot { it.id == agentId }) }
    }

    fun addChat(title: String) {
        viewModelScope.launch {
            val chats = _state.value.chats + ChatThread(UUID.randomUUID().toString(), title, emptyList())
            store.saveChats(chats)
        }
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch { store.saveChats(_state.value.chats.filterNot { it.id == chatId }) }
    }

    fun sendMessage(chatId: String, userText: String) {
        val aiEcho = "[Local model placeholder] $userText"
        viewModelScope.launch {
            val updated = _state.value.chats.map { chat ->
                if (chat.id != chatId) return@map chat
                chat.copy(messages = chat.messages + listOf(
                    ChatMessage("user", userText, System.currentTimeMillis()),
                    ChatMessage("assistant", aiEcho, System.currentTimeMillis())
                ))
            }
            store.saveChats(updated)
        }
    }
}
