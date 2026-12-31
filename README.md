# Orbi Agent for Android — developer preview

A compact, original Android device-control cockpit inspired by the *concept* of computer-use agents. **Not** an official NVIDIA NOCA port or an Ember clone.

## What works in source
- Native Jetpack Compose dark dashboard.
- Explicitly user-initiated Home, Back, Recents, notifications and Quick Settings.
- Screen accessibility-label inspection, tapping named accessible UI controls, and swipe-up.
- No data collection, remote controller, AI API keys, hidden background agent, or cloud uploads.

## Important limitations
NVIDIA NOCA runs desktop agents in isolated OpenShell sandboxes and targets desktop VMs. Android requires its own AccessibilityService and OS permission model. This project does **not** include NOCA's model planner, sandbox architecture, autonomous action chaining, or any model inference. Apps may hide accessibility nodes; secure screens may not be readable; Android OEM behavior varies. This source is not yet build-tested on a device, and lag-free operation cannot be guaranteed.

## Build an APK at no cost using GitHub Actions
1. Create a new GitHub repository and upload all of these files to its `main` branch, including `.github/workflows/android.yml`.
2. Open **Actions → Android APK**. A push to `main` triggers the build. If necessary choose **Run workflow**.
3. When the workflow succeeds, download the `orbi-android-debug-apk` artifact ZIP from the run, extract `app-debug.apk` on Android, and install it.
4. Launch Orbi and tap **Open accessibility settings** to opt in.

You can also import this directory into Android Studio and build the `app` debug variant. Debug builds are for personal testing, not publication.

## Security
The accessibility service can access text from the current app and perform interactions. Only enable it if you trust the source. This initial version stores nothing and has no network calls. Disable it under **Settings → Accessibility → Orbi phone actions** whenever not in use. Do not use it for sensitive workflows such as banking or payments.

## Credit and licensing
Original Android sample source generated for this project. Architecture inspiration: [NVIDIA NOCA](https://github.com/NVIDIA/NOCA), NVIDIA-owned code Apache-2.0. No NVIDIA source code is copied into this sample. The Orbi implementation is offered under MIT (see LICENSE). No affiliation or endorsement implied.
