# React Native sample for the Razorpay POS SDK (Android only)

Two screens: **Login** (SDK `initialize`) and **Home** (one button per SDK operation of the plugin:
pay, Brand / Normal EMI, pre-auth / confirm / release, prepareDevice, printBitmap, checkForIncompleteTransaction,
sendReceipt, printReceipt, serviceRequest, searchTransaction, getTransaction, voidTransaction, attachSignature,
stopPayment, close). It uses the plugin [`packages/react-native-razorpay-pos-sdk`](../../packages/react-native-razorpay-pos-sdk)
through a relative path dependency (`"file:../../packages/react-native-razorpay-pos-sdk"` in `package.json`).

> **Status:** not yet verified with a build or on a device. Treat the steps below as the expected path and report anything that fails.

## Prerequisites

- Node.js and npm, JDK 8 or 11, Android SDK (platform 29, build-tools 29.0.2), React Native 0.63 tooling (`npx react-native`). The sample's `minSdk` is 23 (Android 6.0); the SDK itself supports older devices.
- An Android POS terminal or phone with the Razorpay POS Service App installed, connected to the internet.
- App key, merchant name and user name from the Razorpay POS integration team (pos-integrations@razorpay.com).
- Keep this folder at `samples/react-native` inside the repository: the plugin and its bundled SDK AAR are referenced by relative paths.

## Configure your credentials (no secrets in the repo)

Nothing is configured in source or in a file. The Login screen asks for **app key, merchant name, user name and app mode**
(`DEMO` or `PROD`) every time the app starts and keeps them in memory only. The key is sent as both `demoAppKey` and
`prodAppKey`, like the native sample, so enter a key that matches the app mode.

## Run

```bash
cd samples/react-native
npm install                 # installs React Native and links ../../packages/react-native-razorpay-pos-sdk
npx react-native start      # Metro bundler, in one terminal
npx react-native run-android   # in another terminal, with a device attached
```

`android/gradlew` is the standard Gradle wrapper (wrapper jar identical to the one in `samples/android-native`), set to
download Gradle 6.2. `metro.config.js` makes Metro watch and resolve the plugin folder, which lives outside this app.

## Notes

- Plugin: [`react-native-razorpay-pos-sdk`](../../packages/react-native-razorpay-pos-sdk) (module `RNRazorpayPosSdk`), referenced by relative path; it bundles SDK 3.13.
- Android Gradle Plugin 3.5.4 or newer is required: the SDK 3.13 manifest uses `<queries>`. The sample uses Gradle 6.2, compileSdk 29 and React Native 0.63.4.
- Application id `com.razorpay.pos.sdk.sample.reactnative`, app name "Razorpay POS SDK Sample".
- Requests are built with `JSON.stringify`.
- Android only: the SDK has no iOS version.

## Known limitations

- Release builds are signed with the debug key (`app/build.gradle`); set up your own signing config before shipping.
- Sample app only: no root detection, no `FLAG_SECURE` / backgrounding overlay, no encrypted storage. A production app handling card data needs them.
- The Home screen shows the SDK's `result` JSON in an alert; it does not parse individual fields.
- `jcenter()` is still listed in `android/build.gradle` because the plugin compiles against `react-native:0.20.1`, which is only guaranteed to resolve there.
- Debug builds allow cleartext traffic and the overlay permission (needed by React Native's development menu); the release manifest does not.

## Naming

`com.eze.api.EzeAPI` and other SDK identifiers keep their historical names because they are part of the SDK binary. See [docs/naming.md](../../docs/naming.md).
