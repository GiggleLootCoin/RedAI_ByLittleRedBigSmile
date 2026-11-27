# Red AI

**Created by LittleRedBigSmile.**

A native Android app with a bundled, offline GGUF inference engine and model. The model is bundled in the APK and copied into the app's private storage on first launch so the native engine can memory-map it reliably. Users do not need to find, import or configure model files.

## Device target
- Android 8.0+ application; inference library targets ARM64.
- Designed for the Samsung Galaxy A12 / Android 12 with a small 0.5B quantized model and a 1,024-token context.
- CPU-only inference is used for compatibility. Actual speed, memory use and thermal behaviour must still be measured on the physical Galaxy A12.

## Build
GitHub Actions downloads the licensed model into the build workspace and packages it into the APK. The resulting APK is large (roughly 430 MB plus the application and native runtime). First launch copies the bundled model into private app storage and loads it locally. Allow around 900 MB of free space for installation and first-run extraction. Keep sufficient free storage available.

## Privacy
The chat inference path is local and does not require an API key or a network connection. This build does not yet provide web lookup, image generation, vision, or speech recognition.

## Creator
LittleRedBigSmile
