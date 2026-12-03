# react-native-razorpay-pos-sdk

React Native wrapper (**Android only**) for the Razorpay POS SDK. It exposes the SDK's operations as Promise based
JavaScript functions and bundles the SDK binary `razorpay-pos-sdk-3.13.aar` in `android/libs/`
(byte-identical to [`releases/3.13`](../../releases/3.13)).

> **Status:** not published to npm; use it from this repository (see below). Not yet verified with a build or on a device. The example app is [`samples/react-native`](../../samples/react-native).

## What you need

1. A React Native environment (the sample targets React Native 0.63 / Android Gradle Plugin 3.5.4+). The SDK manifest uses `<queries>`, which needs AGP 3.5.4, 3.6.4, 4.0.1 or newer.
2. An Android phone or POS terminal with the Razorpay POS Service App installed, connected to the internet.
3. App key (or login credentials) and merchant name from the Razorpay POS integration team (pos-integrations@razorpay.com).
4. A Razorpay POS card reader to test card payments.

## Install (from this repository)

Add a relative path dependency to your app's `package.json` and install:

```json
"dependencies": {
  "react-native-razorpay-pos-sdk": "file:../path/to/pos-payments-sdk/packages/react-native-razorpay-pos-sdk"
}
```

React Native >= 0.60 links the Android module automatically. Metro does not follow symlinks outside the app, so add the
plugin folder to `metro.config.js` (see [`samples/react-native/metro.config.js`](../../samples/react-native/metro.config.js)):
`watchFolders` plus `resolver.extraNodeModules` for `react-native-razorpay-pos-sdk` and `react-native`.

### Manual linking (if autolinking is off)

1. `android/settings.gradle`:
   ```
   include ':react-native-razorpay-pos-sdk'
   project(':react-native-razorpay-pos-sdk').projectDir = new File(rootProject.projectDir, '../node_modules/react-native-razorpay-pos-sdk/android')
   ```
2. `android/app/build.gradle`, in `dependencies`: `implementation project(':react-native-razorpay-pos-sdk')`
3. `MainApplication.java`: `import com.razorpay.pos.reactnative.RNRazorpayPosSdkPackage;` and `packages.add(new RNRazorpayPosSdkPackage());` in `getPackages()`.
4. `android/app/src/main/AndroidManifest.xml`: add `tools:replace="android:allowBackup"` to `<application>` (the SDK sets `allowBackup=false`).

The SDK's file provider is based on AndroidX, so the app needs `android.useAndroidX=true`.

## Usage

```javascript
import RNRazorpayPosSdk from 'react-native-razorpay-pos-sdk';

const res = await RNRazorpayPosSdk.initialize(JSON.stringify({
  demoAppKey: '<YOUR_DEMO_APP_KEY>',
  prodAppKey: '<YOUR_PROD_APP_KEY>',
  merchantName: '<YOUR_MERCHANT_NAME>',
  userName: '<YOUR_USER_NAME>',
  currencyCode: 'INR',
  appMode: 'DEMO',
  captureSignature: 'true',
  prepareDevice: 'false',
}));
const json = JSON.parse(res);          // {status: 'success' | 'fail', result, error}
```

Every method takes its request as a **JSON string** (use `JSON.stringify`) and returns a Promise that resolves with the
SDK's JSON response string. Request and response fields are those described in the [SDK documentation](../../docs/README.md).

| Method | Argument |
|---|---|
| `initialize`, `sendReceipt`, `serviceRequest`, `searchTransaction`, `getTransaction`, `attachSignature`, `pay`, `brandEMITransaction`, `normalEMITransaction`, `preAuth`, `confirmPreAuth`, `releasePreAuth`, `stopPayment` | request JSON string |
| `checkForIncompleteTransaction` | request JSON string or `null` |
| `voidTransaction`, `printReceipt` | transaction id string |
| `prepareDevice`, `printBitmap`, `close` | none |

Not exposed (use `pay` with a `paymentMode` instead): `cardTransaction`, `cashTransaction`, `walletTransaction`,
`chequeTransaction`, `upiTransaction`, `remotePayment`, `qrCodeTransaction`, `checkForUpdates`, `getCardInfo`.
`printBitmap()` prints a screenshot of whatever is on screen, so do not call it while sensitive data is visible.

### Promise behaviour

- The Promise **resolves** with the response string when the SDK answers, including a failed operation
  (`{"status":"fail","error":{...}}`): check `status` / `error.code` in the JSON.
- It **rejects** (error `code`) when the request is not valid JSON (`E_INVALID_REQUEST`), the app has no foreground
  Activity (`E_NO_ACTIVITY`), the SDK call throws (`E_SDK_CALL`), the user leaves the SDK screen without an answer
  (`E_CANCELLED`), or the same operation is started while it is still running (`E_IN_PROGRESS`; the running call is not affected).

## Known limitations

- Compiles against `com.facebook.react:react-native:0.20.1` (resolved from the app's repositories) and runs on the app's own React Native version. Upgrade this pin together with a tested React Native version.
- No TypeScript typings yet.
- The library module itself is built with `minSdk` 21; set your app's `minSdk` according to your own policy (the sample app uses 23).
- `printBitmap` and the SDK responses can contain card-related data: do not log them or send them to analytics.

## Naming

`com.eze.api.EzeAPI` and the other SDK identifiers keep their historical names because they are part of the SDK binary. See [docs/naming.md](../../docs/naming.md).
