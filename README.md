# RedAI

**Created by LittleRedBigSmile.**

RedAI is a native Android AI companion with two complementary brains:

- **Online brain (optional):** connects to a user-selected OpenAI-compatible HTTPS provider for stronger general reasoning, longer answers and more demanding tasks. Credentials are encrypted using Android Keystore. The user controls the provider, model and any applicable free quota or charges.
- **Offline brain:** a fixed, build-pinned Qwen2.5 0.5B Instruct GGUF model, downloaded once and verified with SHA-256. It provides basic private chat when the phone is offline or the online provider is not configured or unavailable.

The online brain is attempted first when configured. If it fails, RedAI falls back to the local model when installed. Web lookup remains optional and its retrieved text is passed to whichever brain answers.

## Device target
- Android 8.0+; ARM64 native inference.
- Tuned conservatively for Samsung Galaxy A12 / Android 12 with CPU inference and a small local context.
- A 0.5B local model is deliberately modest: it is not equivalent to a large cloud model. The optional online brain is the route to stronger capability on lower-powered phones.
- Physical Galaxy A12 performance, thermal behaviour and memory use still require device testing.

## Online brain setup
Open **BRAIN SETTINGS** in the app and enter:
1. An OpenAI-compatible HTTPS API endpoint (base URL or full `/chat/completions` URL).
2. The exact model identifier supplied by that provider.
3. Your API key.

RedAI does not bundle a paid provider or promise unlimited free inference. Some providers offer free quotas; availability, limits and terms can change. Never share your API key. RedAI stores it encrypted with Android Keystore, not as plain-text preferences. Clear Online Brain removes the saved provider credentials.

## Offline brain setup
The lightweight APK does not bundle the large model weights. The app downloads the fixed model automatically during first setup, verifies its expected byte size and SHA-256, and caches it in private app storage. Use Wi-Fi and keep at least 600 MB free. Once installed, local chat works without an internet connection.

The installer is kept below 80 MB. GitHub Actions publishes the fixed model as a pinned release asset and the Android installer under the `redai-v0.3.0-preview` release tag until a stable signed release is prepared.

## Current capabilities
- Online-first / offline-fallback text chat.
- Private on-device conversation history (most recent 60 messages).
- Optional DuckDuckGo web lookup with source URLs/snippets.
- Android speech dictation where a recognition service is installed.
- Android system text-to-speech with a picker for installed voices.
- Encrypted storage for online provider credentials.

Image generation and image understanding are not included in this native preview. They must not be represented as working until separately implemented and tested. Hands-free continuous voice conversation is also not included yet.

## Installation and updates
The preview APK is signed with the GitHub Actions runner's debug key, not a persistent production keystore. Separate CI runs may have different signing certificates. If Android refuses to update an earlier CI install, uninstall that earlier test build before installing the new one; uninstalling removes local chat history and the downloaded brain. A stable private signing key is required for seamless updates.

## Privacy
Offline inference stays on the phone. When the online brain is configured, chat history sent for a reply is sent to the selected provider; optional web lookup sends the search query to DuckDuckGo. Provider privacy policies apply to online requests. Voice dictation and playback use Android speech services and their own privacy behaviour. Building and publishing the app and model require internet access on GitHub Actions.

## Creator
LittleRedBigSmile
