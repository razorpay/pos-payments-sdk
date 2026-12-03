# Naming: why do some names still say Eze or Ezetap?

The SDK was first built and released under the name **Ezetap**. The product is now called **Razorpay POS**. The documentation, the samples and the file names in this repository use the new name.

The compiled SDK is unchanged. Names that are fixed inside the compiled library, inside the apps installed on the devices, or on the Razorpay POS servers cannot be renamed without a new SDK release and a change in every app that uses the SDK. Those names are part of the SDK's API. **Use them exactly as written, and treat them as stable.**

## Names you must keep using

| Name | Where you meet it | Why it stays |
|---|---|---|
| `com.eze.api.EzeAPI` | Your Java code: every call is `EzeAPI.<method>(...)` | The class name inside the compiled library |
| `com.eze.api.EzeAPIActivity` | The merged manifest | The activity class inside the library |
| `com.eze.api.EzeAPIPlugin` | Cordova `config.xml` (`<feature name="EzeAPIPlugin">`) and `cordova.exec(..., "EzeAPIPlugin", ...)` | The Cordova bridge class and name registered by the library. See [Cordova](platforms/cordova.md) |
| `com.eze.api.EzeAPIConstants`, `com.ezetap.sdk.EzeConstants`, and the rest of the packages `com.eze.api` and `com.ezetap.sdk` | Stack traces, ProGuard rules | The package and class names inside the library |
| `com.ezetap.sdk.EzetapFileProvider` | The merged manifest | The file provider class inside the library |
| `${applicationId}.EzetapFileProvider` | The merged manifest (the provider authority) | The library builds this text in code: `getPackageName() + ".EzetapFileProvider"` |
| `com.ezetap.service`, `com.ezetap.service.demo`, `com.ezetap.service.prod`, `com.ezetap.service.rzp` | `<queries>` in the merged manifest, and the app list on the device | The package ids of the Razorpay POS App on the devices. See below |
| `<package>.EZESERV` | The intent that the SDK sends to the POS App | The action name the POS App answers to |
| `appKey`, `demoAppKey`, `prodAppKey`, `appMode`, `jsonReqData`, `txnId`, `response` and the other field and extra names | Your request and response JSON, and the intent extra `response` | The names the SDK and the POS App read and write |
| `EZETAP_0000xxx`, `EZETAP_1000xxx`, `EZECLI_3230xx`, `ERROR_3230xx` | `error.code` in every failed response | Codes returned by the servers and the SDK. See [Error codes](errors.md) |
| `demo.ezetap.com`, `www.ezetap.com`, `sandbox.ezetap.com` (and other `*.ezetap.com` hosts) | The demo portal, the production endpoints | These are live hostnames. They keep working under these names |
| Dart package `ezetap_sdk`, import `package:ezetap_sdk/ezetap_sdk.dart`, class `EzetapSdk` | Flutter apps | A package that is already published on pub.dev: a legacy name until a Razorpay-named package is published. See [Flutter](platforms/flutter.md) |

### The POS App package ids

The Razorpay POS App is the app on the device that processes the payment. It is installed under one of these package ids:

| Package id | Used for |
|---|---|
| `com.ezetap.service.demo` | The demo (testing) POS App |
| `com.ezetap.service.prod` | The production POS App |
| `com.ezetap.service.rzp` | The POS App installed from Google Play, for phones |
| `com.ezetap.service` | Listed in `<queries>` so that the SDK can see the app on Android 11 and higher |

The SDK chooses between them as described in [Initialize](initialize.md#demo-and-prod).

## Names that changed

| Before | Now |
|---|---|
| The repository `ezetap/android-payments-sdk` | `razorpay/pos-payments-sdk` |
| SDK files `ezetapandroidsdk_<version>.aar` and `ezetapandroidsdk-<version>.aar` | `razorpay-pos-sdk-<version>.aar`. The files themselves are unchanged. See [`releases/`](../releases/README.md) |
| The product names "Ezetap SDK" and "Ezetap Service Application" | "Razorpay POS SDK" and "Razorpay POS App" |
| React Native package `react-native-ezetap-sdk`, module `RNEzetapSdk`, Java package `com.ezetapsdk`, classes `RNEzetapSdkPackage` and `RNEzetapSdkModule` | `react-native-razorpay-pos-sdk` (not published to npm), module `RNRazorpayPosSdk`, Java package `com.razorpay.pos.reactnative`. See [React Native](platforms/react-native.md) |
| Sample app ids | `com.razorpay.pos.sdk.sample.*`. See the [samples](../samples/android-native/) |
| The partner documentation portal | The pages in this `docs/` folder |
| Support and sales addresses at the former company domain | pos-integrations@razorpay.com |

## Where you will still see the old names

- In the merged `AndroidManifest.xml` of your app: `EzeAPIActivity` and `EzetapFileProvider`.
- In your code: `import com.eze.api.EzeAPI;`.
- In Logcat and stack traces: `com.eze.api.*`, `com.ezetap.sdk.*`.
- In the error codes.
- On the device: the POS App packages `com.ezetap.service.*`.
- In the text of some server error messages, which can still mention the former product name.
- In the text of some SDK messages, which call the Razorpay POS App the "service app" (for example the error messages of `EZECLI_323002` to `EZECLI_323005`, and the prompt "Install Razorpay Service App from the Play Store"). The messages are part of the SDK library, so this documentation quotes them as they are.

None of this affects how the SDK works.
