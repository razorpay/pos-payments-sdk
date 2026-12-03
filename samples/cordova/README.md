# Cordova sample, with a full-feature native reference

**Full-feature reference; start from [`samples/android-native`](../android-native).**
This is the full-featured Razorpay POS SDK sample. It shows

1. **Every SDK operation once**, with its request payload, in one Android activity
   ([`NativeSampleActivity.java`](src/com/razorpay/pos/sdk/sample/cordova/NativeSampleActivity.java), about 1,200 lines: initialize, prepareDevice, card / cash / cheque / wallet / UPI / QR / remote pay, EMI, search, void, attach signature, print, stop payment, service request, ...), and
2. **How to call the SDK from an Apache Cordova web app** (`assets/www`, bridge name `EzeAPIPlugin`).

If you only want to integrate the SDK in a native app, use `samples/android-native`. If you build a Cordova
app, read the Cordova part below.

> **Status:** not yet verified with a build or on a device. Treat the build steps below as the expected path and report anything that fails.

## What is in here

| Path | Purpose |
|---|---|
| `src/com/razorpay/pos/sdk/sample/cordova/MainActivity` | Launcher: buttons for the native sample, the Cordova sample and Settings |
| `.../Setting` | Settings screen: API key (memory only), merchant name, user name, app mode (the last three in this app's private SharedPreferences) |
| `.../NativeSampleActivity` | Full-feature native reference (see above) |
| `.../CordovaSampleActivity` | `CordovaActivity` host that loads `assets/www/index.html` |
| `assets/www` | The Cordova web app: `form.html` (UI), `js/pos-sdk-helper.js` (all SDK calls) |
| `res/xml/config.xml` | Cordova config; registers the bridge `<feature name="EzeAPIPlugin">` (class `com.eze.api.EzeAPIPlugin`, shipped inside the SDK AAR) |
| `CordovaLib/` | Vendored Apache Cordova-Android 4.1.1 library (Apache-2.0 headers kept). Changed from upstream in three places, each marked with a comment: `file://` pages cannot read other origins, WebView permission requests (camera, microphone, location) are denied, and TLS certificate errors always cancel the load, in debug builds too |

## Prerequisites

- Android Studio 4.0 - 4.2 (Android Gradle Plugin 4.0.2, Gradle 6.1.1 or newer 6.x, JDK 8 or 11), Android SDK platform 30 and build-tools 29.0.2. The sample's `minSdk` is 23 (Android 6.0); the SDK itself supports older devices.
  No Gradle wrapper is committed: open the folder in Android Studio and let it pick a Gradle 6.x distribution.
- The SDK binary `razorpay-pos-sdk-3.13.aar` from [`../../releases/3.13`](../../releases/3.13). It is **not copied** into this sample:
  `build.gradle` points a relative `flatDir` at `../../releases/3.13`, so keep the sample inside this repository layout.
- A POS terminal / phone with the Razorpay POS Service App installed, and demo credentials from the Razorpay POS integration team (pos-integrations@razorpay.com).

## Configure your credentials (no secrets in the repo)

Nothing secret is stored in a file of this repository; credentials are typed in at run time.

- **Native sample:** run the app, tap **Settings**, enter API key, merchant name, user name and app mode (`DEMO` or `PROD`), tap *Set Merchant*, then open the native sample and tap *Initialize*.
  The API key is kept in memory only, so after the app process is killed Settings must be filled in again; the other three values are remembered in private SharedPreferences.
- **Cordova sample:** type app key, merchant name, user name and app mode into the first four fields of the page and tap *Initialize*. They live in the page only.
- Both samples send the same key as `demoAppKey` and `prodAppKey`, so enter a key that matches the app mode.

## Run

1. Open this folder (`samples/cordova`) in Android Studio, let Gradle sync.
2. Run the `app` configuration on a device.
3. *Native app* / *Cordova App* / *Settings* appear on the first screen.

## Integration notes

- Dependency: `implementation(name: 'razorpay-pos-sdk-3.13', ext: 'aar')` plus `androidx.core:core` (the SDK's provider is AndroidX based) and `android.useAndroidX=true`.
- `compileSdk` is 30 (`project.properties`), required by the 3.13 manifest (`requestLegacyExternalStorage`).
- The SDK manifest already contains `EzeAPIActivity`, `<queries>` for the Service App packages and the file provider; the provider block in `AndroidManifest.xml` is kept only for explicitness. The provider class and the `<applicationId>.EzetapFileProvider` authority are fixed by the SDK binary and must not be renamed.
- Cordova: the bridge action for "check for Service App update" is `checkForUpdates` (not `update`, which the SDK does not recognise).
- Hardening of the sample: no credential literals anywhere, API key held in memory only, `<access origin="*"/>` removed and Cordova `loglevel` set to `ERROR` in `res/xml/config.xml`, `android:exported` set explicitly on every activity, `minSdk` 23.

## Known limitations

- `build.gradle` is the Cordova-generated file for Cordova-Android 4.1.1. `jcenter()` is still listed because AGP 4.0.x may need it; remove it when you upgrade AGP.
- Cordova-Android 4.1.1 (2015) is old. Its `cordova.js` evaluates native messages with `eval`, so the Content-Security-Policy in `form.html` / `index.html` still contains `'unsafe-eval'`. Removing it needs a newer Cordova-Android; do that, and review the policy, before you reuse this page in a real app.
- Sample apps only: no root detection, no `FLAG_SECURE` / backgrounding overlay, no encrypted storage. A production app handling card data needs them.
- The SDK response is shown in a Toast and on screen by `NativeSampleActivity` for demonstration (it is not logged). Do not show it like that in a production app.
- The Cordova page demonstrates a subset of the operations (initialize, prepareDevice, card sale / cashback / cash@POS, cash, wallet, cheque, pay, UPI, remote pay, QR, normal / brand EMI, search, void, attach signature, close, check for updates). The native activity demonstrates all of them.

## Naming

Class `com.eze.api.EzeAPI`, the bridge name `EzeAPIPlugin` and the file provider `EzetapFileProvider` are part of the SDK binary and keep their historical names. See [docs/naming.md](../../docs/naming.md).
