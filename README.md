# Red AI

**Created by LittleRedBigSmile.**

A native Android app with a bundled offline GGUF model. The model is included in the APK and copied into private app storage on first launch; users do not need to locate or configure model files.

## Device target
- Android 8.0+; ARM64 native inference.
- Tuned conservatively for the Samsung Galaxy A12 / Android 12 using a 512-token context and two CPU threads to reduce memory pressure.
- CPU-only inference for broad compatibility. Actual speed, memory use and thermal behaviour still require testing on the physical Galaxy A12.

## Build and storage
GitHub Actions downloads the licensed model during the build and packages it into the APK. The APK is roughly 430 MB plus the application and native runtime. First launch copies the model into private app storage. Keep substantial free storage available (around 900 MB is a sensible minimum for install and first-run extraction).

## Current feature boundaries
This engineering build provides local text chat with the bundled model and a private on-device conversation history (up to the most recent 60 messages), with a clear-history control. It includes optional DuckDuckGo instant-answer web lookup when the WEB toggle is enabled; this is a lightweight source/snippet lookup, not a full browser or comprehensive search engine. It also includes speech dictation through the Android speech-recognition service (offline recognition is requested where supported) and local speech playback through the Android system text-to-speech voice. Voice quality and offline availability depend on the speech engines and language packs installed on the phone. It does not yet include image generation or image understanding. Those features must not be represented as working until they are implemented and tested.

## Privacy
The local chat inference path does not require an API key or network connection after installation. Optional WEB lookup sends the search query to DuckDuckGo and requires an internet connection; leave WEB off for fully offline chat. Voice dictation and playback use Android's installed system speech services and do not require a Red AI API key. Building the APK requires internet access on the GitHub Actions runner.

## Creator
LittleRedBigSmile
