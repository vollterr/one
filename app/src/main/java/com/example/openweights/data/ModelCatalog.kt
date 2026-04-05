package com.example.openweights.data

import com.example.openweights.model.Capability
import com.example.openweights.model.ModelSpec
import com.example.openweights.model.QualityMetrics

object ModelCatalog {
    val models: List<ModelSpec> = listOf(
        ModelSpec(
            id = "qwen3-8b-q4",
            name = "Qwen3 8B Instruct Q4_K_M",
            sizeGb = 4.9,
            minimumRamGb = 8,
            description = "Strong general-purpose model with good reasoning and tool usage support.",
            strengths = listOf("Excellent instruction following", "Good coding", "Long context"),
            weaknesses = listOf("Not true multimodal in GGUF form", "Can be verbose"),
            metrics = QualityMetrics(71.2, 35.6, 86.4, 32768, 8.0, "Q4_K_M"),
            capabilities = setOf(Capability.TEXT, Capability.TOOL_USE),
            ggufUrl = "https://huggingface.co/bartowski/Qwen3-8B-GGUF"
        ),
        ModelSpec(
            id = "llama3.1-8b-q4",
            name = "Llama 3.1 8B Instruct Q4_K_M",
            sizeGb = 4.7,
            minimumRamGb = 8,
            description = "Reliable all-around local model with broad community support.",
            strengths = listOf("Stable outputs", "Strong ecosystem", "Good quality/speed balance"),
            weaknesses = listOf("Reasoning trails behind larger models", "No native image understanding"),
            metrics = QualityMetrics(68.9, 31.2, 82.1, 8192, 8.0, "Q4_K_M"),
            capabilities = setOf(Capability.TEXT, Capability.TOOL_USE),
            ggufUrl = "https://huggingface.co/bartowski/Meta-Llama-3.1-8B-Instruct-GGUF"
        ),
        ModelSpec(
            id = "phi4-mini-q4",
            name = "Phi-4 Mini Instruct Q4_K_M",
            sizeGb = 2.6,
            minimumRamGb = 6,
            description = "Compact model for mid-tier phones where memory is constrained.",
            strengths = listOf("Fast", "Low memory footprint", "Useful short-form reasoning"),
            weaknesses = listOf("Lower factual breadth", "Shorter context usage"),
            metrics = QualityMetrics(62.0, 25.1, 78.2, 8192, 3.8, "Q4_K_M"),
            capabilities = setOf(Capability.TEXT),
            ggufUrl = "https://huggingface.co/bartowski/Phi-4-mini-instruct-GGUF"
        ),
        ModelSpec(
            id = "moondream2-q4",
            name = "Moondream 2 Vision Q4",
            sizeGb = 2.0,
            minimumRamGb = 6,
            description = "Lightweight vision-language model for on-device image Q&A.",
            strengths = listOf("Image captioning", "Visual Q&A", "Runs on smaller devices"),
            weaknesses = listOf("Lower text-only reasoning", "Limited context"),
            metrics = QualityMetrics(null, null, null, 4096, 2.0, "Q4"),
            capabilities = setOf(Capability.IMAGE, Capability.MULTIMODAL, Capability.TEXT),
            ggufUrl = "https://huggingface.co/vikhyatk/moondream2"
        )
    )
}
