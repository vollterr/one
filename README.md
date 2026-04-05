# OpenWeights Android

Lightweight Android app scaffold for running and managing open-weights GGUF models on-device.

## Features

- Hardware profiling on launch (RAM, ABI, free storage) and local model recommendations.
- Curated GGUF model catalog with direct download links, strengths/weaknesses, benchmark metrics, and capability badges (text/image/audio/multimodal/tool-use).
- Download tracking section and model interaction area scaffold.
- ChatGPT-style multi-thread chat list with create/delete/resume flows.
- Background agent tasks using WorkManager with a sample Gumtree monitoring agent.

## Notes

- The local model inference hook currently uses a placeholder response in `sendMessage`; connect to llama.cpp Android bindings for production inference.
- The listing monitor worker currently performs a simple HTML link scrape and notification.

## Build

```bash
./gradlew assembleDebug
```
