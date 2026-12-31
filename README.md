# Orbi · Android 8+

An independent phone controller inspired by Ember and the approval step in NVIDIA NOCA. Uses a fixed set of English commands. There is no desktop runtime, AI model or autonomous execution.

## Test on a phone

1. Install the signed non-debug trial APK from the Android workflow artifact. Builds use temporary debug keys. A new build may require uninstalling the previous test app.
2. Type **Open** followed by the exact launcher name, such as **Open YouTube**. Confirm with **Open app**. Or use **Speak** and check the transcript first. Android speech recognition may use the network. Orbi itself has no internet permission.
3. For navigation, enable **Orbi Mobile phone actions** in Accessibility settings. Only enable this powerful permission if you trust the build. Android may restrict services installed from outside an app store.
4. Return to Orbi and select **Show floating button**. Open a long page, tap ◎ and try **Scroll down**, **Scroll up**, **Back** and **Home**. Hold ◎ to switch edges.
5. **Choose a label** scans a limited number of accessible controls on request. Tap a named button to activate it immediately. Hidden, unlabeled or repeated buttons may be unavailable. Avoid sensitive apps and transactions. **Hide Orbi** removes the overlay. Disable the service in Android Settings to revoke access.

No command history, analytics or remote inputs. The accessibility service can access screen content. The picker skips password and editable nodes. The system voice provider operates under its own settings.

## Build

Use JDK 17, Android SDK 35 and Gradle 8.10.2. Run `gradle :app:testDebugUnitTest :app:assembleDebug`. The Android workflow builds the mobile release variant (com.orbi.agent.mobile) with a temporary signing key, checks the signature and uploads Orbi.apk. Unit tests cover command parsing only. Device compatibility and latency require physical testing.
