package com.example.openweights.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.openweights.model.AgentDefinition
import com.example.openweights.model.ChatThread
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore("openweights_store")

class LocalStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val agents = stringPreferencesKey("agents")
        val chats = stringPreferencesKey("chats")
        val downloaded = stringPreferencesKey("downloaded")
    }

    fun agentsFlow(): Flow<List<AgentDefinition>> =
        context.dataStore.data.map { parseList(it, Keys.agents) }

    fun chatsFlow(): Flow<List<ChatThread>> =
        context.dataStore.data.map { parseList(it, Keys.chats) }

    fun downloadedModelsFlow(): Flow<List<String>> =
        context.dataStore.data.map { parseList(it, Keys.downloaded) }

    suspend fun saveAgents(agents: List<AgentDefinition>) = write(Keys.agents, agents)
    suspend fun saveChats(chats: List<ChatThread>) = write(Keys.chats, chats)
    suspend fun saveDownloaded(ids: List<String>) = write(Keys.downloaded, ids)

    private inline fun <reified T> parseList(prefs: Preferences, key: Preferences.Key<String>): List<T> {
        val payload = prefs[key] ?: "[]"
        return runCatching { json.decodeFromString(payload) }.getOrDefault(emptyList())
    }

    private suspend inline fun <reified T> write(key: Preferences.Key<String>, value: List<T>) {
        context.dataStore.edit { prefs ->
            prefs[key] = json.encodeToString(value)
        }
    }
}
