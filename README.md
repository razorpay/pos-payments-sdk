# Razorpay POS Payment SDK

Accept card, UPI, QR and wallet payments from your own app on a Razorpay POS device. Build your app natively for Android, or with Cordova, React Native or Flutter.

Your app calls a few SDK methods. The SDK hands the payment over to the **Razorpay POS App** on the device, which talks to the card reader and to Razorpay, and returns the result to your app.

```
Your app  ──►  SDK (.aar)  ──►  Razorpay POS App  ──►  card reader + Razorpay servers
   ▲                                      │
   └────────── result in onActivityResult ┘
```

## Platforms

The SDK is an Android library, so it runs on a Razorpay POS terminal or on an Android phone with the Razorpay POS App. Pick the guide for the way your app is built:

| Your app is built with | Guide | Sample app |
|---|---|---|
| Native Android (Java or Kotlin) | [Quick start](#quick-start-native-android) below, then [Getting started](docs/getting-started.md) | [`samples/android-native`](samples/android-native) |
| Apache Cordova | [Cordova](docs/platforms/cordova.md): the `EzeAPIPlugin` bridge comes with the SDK | [`samples/cordova`](samples/cordova) |
| React Native | [React Native](docs/platforms/react-native.md): the wrapper is in [`packages/react-native-razorpay-pos-sdk`](packages/react-native-razorpay-pos-sdk) | [`samples/react-native`](samples/react-native) |
| Flutter | [Flutter](docs/platforms/flutter.md): uses the pub.dev package `ezetap_sdk` | [`samples/flutter`](samples/flutter) |

Every platform uses the same request and response fields, so the [documentation](docs/README.md) of each call applies to all of them. There is no iOS version: Razorpay POS devices run Android.

## Quick start (native Android)

1. **Get credentials.** Ask Razorpay POS for a demo app key (testing) and, later, a production app key.
2. **Add the SDK.** Download [`razorpay-pos-sdk-3.13.aar`](releases/3.13/razorpay-pos-sdk-3.13.aar) into your app's `libs/` folder and add:

   ```gradle
   // settings.gradle or the project's build.gradle
   repositories { flatDir { dirs 'libs' } }

   // app/build.gradle
   dependencies {
       implementation(name: 'razorpay-pos-sdk-3.13', ext: 'aar')
       implementation 'androidx.core:core:1.9.0'   // the SDK needs it; an AAR does not bring its own dependencies
   }
   ```

   Nothing else is needed in your manifest: the SDK's own manifest is merged automatically.
3. **Initialize once**, after your user logs in:

   ```java
   JSONObject request = new JSONObject()
           .put("appMode", "DEMO")                      // "PROD" for real payments
           .put("demoAppKey", "<YOUR_DEMO_APP_KEY>")
           .put("prodAppKey", "<YOUR_PROD_APP_KEY>")    // the SDK requires this field in every mode
           .put("merchantName", "<MERCHANT_NAME>")
           .put("userName", "<USER_ID>")
           .put("currencyCode", "INR")
           .put("captureSignature", "false")
           .put("prepareDevice", "false");
   EzeAPI.initialize(this, REQUEST_CODE_INITIALIZE, request);
   ```
4. **Take a payment:**

   ```java
   JSONObject references = new JSONObject().put("reference1", "<UNIQUE_ORDER_ID>");
   JSONObject request = new JSONObject()
           .put("amount", 100.00)
           .put("options", new JSONObject().put("references", references));
   EzeAPI.pay(this, REQUEST_CODE_PAY, request);
   ```
5. **Read the result** in `onActivityResult`. A payment is complete only when `result.txn.status` is `AUTHORIZED`:

   ```java
   @Override
   protected void onActivityResult(int requestCode, int resultCode, Intent data) {
       super.onActivityResult(requestCode, resultCode, data);
       if (requestCode == REQUEST_CODE_PAY && data != null && data.hasExtra("response")) {
           JSONObject response = new JSONObject(data.getStringExtra("response"));
           if (resultCode == RESULT_OK) {
               JSONObject txn = response.getJSONObject("result").getJSONObject("txn");
               // txn.getString("txnId"), txn.getString("status") ...
           } else {
               JSONObject error = response.getJSONObject("error");
               // error.getString("code"), error.getString("message")
           }
       }
   }
   ```

A complete, runnable version of this is the [Android native sample](samples/android-native). The full guide is in [`docs/`](docs/README.md).

## Requirements

* A Razorpay POS device, or an Android phone with the Razorpay POS App
* Android 5.0 (API 21) or higher
* A demo app key to test; a production app key to go live
* An internet connection on the device
* For Cordova, React Native or Flutter: the prerequisites in the [platform guide](#platforms) and in the sample's README

## What is in this repository

| Folder | Contents |
|---|---|
| [`releases/`](releases/README.md) | The SDK binaries (`.aar`) for every version, with checksums |
| [`docs/`](docs/README.md) | Step-by-step guides and the API reference |
| [`samples/android-native/`](samples/android-native) | **Start here.** Smallest working Android app |
| [`samples/cordova/`](samples/cordova) | Cordova sample and a full-feature native reference |
| [`samples/react-native/`](samples/react-native) | React Native sample |
| [`samples/flutter/`](samples/flutter) | Flutter sample |
| [`packages/react-native-razorpay-pos-sdk/`](packages/react-native-razorpay-pos-sdk) | React Native wrapper around the SDK |
| [`CHANGELOG.md`](CHANGELOG.md) | What changed in each SDK version |
| [`CONTRIBUTING.md`](CONTRIBUTING.md), [`SECURITY.md`](SECURITY.md) | How to propose a change, and how to report a vulnerability |

## Versions

The current version is **3.13**. Earlier versions stay in [`releases/`](releases/README.md) only so that existing apps can still be rebuilt; start new integrations on 3.13. See the [changelog](CHANGELOG.md).

## Environments

| `appMode` | Use it for | Key the SDK sends |
|---|---|---|
| `DEMO` | Testing and development | `demoAppKey` |
| `PROD` | Real payments | `prodAppKey` |

Test your integration in `DEMO` first. When Razorpay POS has verified it, switch `appMode` to `PROD` and use your production key. See [initialize](docs/initialize.md) and [go live](docs/go-live.md).

## Why do some names still say "Eze" or "Ezetap"?

The SDK was originally built under the Ezetap name, and the compiled library keeps its original class and package names (`com.eze.api.EzeAPI`, `com.ezetap.sdk`, the `EzetapFileProvider`, the `com.ezetap.service.*` app ids). Your code must use those names. Everything else - documentation, samples, file names - uses the Razorpay name, except the pub.dev package `ezetap_sdk` that the Flutter sample depends on. See [naming](docs/naming.md).

## Support

Integration questions: email **pos-integrations@razorpay.com**, or open an issue.

Security problems: do not open an issue; follow [SECURITY.md](SECURITY.md).

## License

MIT Licensed. See [LICENSE](LICENSE).
