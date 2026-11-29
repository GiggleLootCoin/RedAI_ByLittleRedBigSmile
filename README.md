# Red AI

**Created by LittleRedBigSmile.**

A native Android app with a fixed, build-pinned offline GGUF brain. The lightweight APK does not bundle the large weights; the app downloads the same verified model automatically during first setup and stores it in private app storage. Users never need to find, upload or configure model files.

## Device target
- Android 8.0+; ARM64 native inference.
- Tuned conservatively for the Samsung Galaxy A12 / Android 12 using a 512-token context and two CPU threads to reduce memory pressure.
- CPU-only inference for broad compatibility. Actual speed, memory use and thermal behaviour still require testing on the physical Galaxy A12.

## Build and storage
GitHub Actions downloads the model during the build and publishes it as a pinned GitHub release asset. The Android installer is kept below 80 MB. First setup downloads the approximately 409 MiB brain over the internet, verifies its SHA-256, and caches it privately. Use Wi-Fi and keep at least 600 MB free. After setup, local chat works offline. The installable APK is published under the `redai-v0.3.0-preview` GitHub release.

## Current feature boundaries
This engineering build provides local text chat with the bundled model and a private on-device conversation history (up to the most recent 60 messages), with a clear-history control. It includes optional DuckDuckGo instant-answer web lookup when the WEB toggle is enabled; this is a lightweight source/snippet lookup, not a full browser or comprehensive search engine. It also includes speech dictation through the Android speech-recognition service (offline recognition is requested where supported) and local speech playback through the Android system text-to-speech engine, with a picker for voices already installed on the phone. Voice quality and offline availability depend on the speech engines and language packs installed on the phone. It does not yet include image generation or image understanding. Those features must not be represented as working until they are implemented and tested.

## Installation and update note

The preview APK is signed with the GitHub Actions runner's debug key, not a persistent production keystore. Separate CI runs may have different signing certificates. If Android refuses to update an earlier CI install, uninstall that earlier test build before installing the new one; uninstalling removes its local chat history and downloaded brain. A stable private signing key is required for seamless updates.

## Privacy
The local chat inference path does not require an API key or network connection after installation. Optional WEB lookup sends the search query to DuckDuckGo and requires an internet connection; leave WEB off for fully offline chat. Voice dictation and playback use Android's installed system speech services and do not require a Red AI API key. Building the APK and publishing the fixed brain require internet access on the GitHub Actions runner. First-time installation requires internet access only to fetch the brain; subsequent local chat does not.

## Creator
LittleRedBigSmile
