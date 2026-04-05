package com.example.openweights.model

import kotlinx.serialization.Serializable

@Serializable
data class HardwareProfile(
    val totalRamGb: Int,
    val abi: String,
    val hasNpu: Boolean,
    val storageFreeGb: Int
)

@Serializable
data class QualityMetrics(
    val mmlu: Double?,
    val gpqa: Double?,
    val gsm8k: Double?,
    val contextWindow: Int,
    val paramsBillions: Double,
    val quantization: String
)

enum class Capability { TEXT, IMAGE, AUDIO, MULTIMODAL, TOOL_USE }

@Serializable
data class ModelSpec(
    val id: String,
    val name: String,
    val sizeGb: Double,
    val minimumRamGb: Int,
    val description: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val metrics: QualityMetrics,
    val capabilities: Set<Capability>,
    val ggufUrl: String
)

@Serializable
data class AgentDefinition(
    val id: String,
    val name: String,
    val prompt: String,
    val queryUrl: String,
    val enabled: Boolean = true,
    val lastSeenId: String? = null
)

@Serializable
data class ChatThread(
    val id: String,
    val title: String,
    val messages: List<ChatMessage>
)

@Serializable
data class ChatMessage(
    val role: String,
    val content: String,
    val timestamp: Long
)
