# Razorpay POS Payment SDK

Accept card, UPI, QR and wallet payments from your own Android app on a Razorpay POS device.

Your app calls a few SDK methods. The SDK hands the payment over to the **Razorpay POS App** on the device, which talks to the card reader and to Razorpay, and returns the result to your app.

```
Your app  ──►  SDK (.aar)  ──►  Razorpay POS App  ──►  card reader + Razorpay servers
   ▲                                      │
   └────────── result in onActivityResult ┘
```

## Platform

The SDK is a native Android library for apps written in Java or Kotlin. It runs on a Razorpay POS terminal or on an Android phone with the Razorpay POS App. Follow the [quick start](#quick-start-native-android) below, then the [integration guide](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds), which covers every API, the payment result, error codes and going live. The [Android native sample](samples/android-native) is a complete, working app.

There is no iOS version: Razorpay POS devices run Android.

## Quick start (native Android)

1. **Get credentials.** Ask Razorpay POS for an EXT-DEV app key (testing) and, later, a production app key.
2. **Add the SDK.** Download [`razorpay-pos-payments-sdk-4.01.aar`](releases/4.01/razorpay-pos-payments-sdk-4.01.aar) into your app module's `libs/` folder (`app/libs/`) and add it to the module's dependencies. No repository setup is needed.

   ```gradle
   // app/build.gradle
   dependencies {
       implementation files('libs/razorpay-pos-payments-sdk-4.01.aar')
   }
   ```

   ```kotlin
   // app/build.gradle.kts
   dependencies {
       implementation(files("libs/razorpay-pos-payments-sdk-4.01.aar"))
   }
   ```

   Add the AAR to your app module. If your payment code is in one of your own library modules, use `compileOnly` with the same `files(...)` line there and keep `implementation` in the app module: Android Gradle Plugin cannot package a local `.aar` inside another library.

   Nothing else is needed in your manifest: the SDK's activity, permissions and `<queries>` for the Razorpay POS App are merged automatically, and the SDK does not change your app's own attributes. The SDK keeps its own data in your app's no-backup storage, so it is never included in Android backups or device transfers, whatever your `android:allowBackup` setting.
3. **Initialize once**, after your user logs in:

   ```java
   JSONObject request = new JSONObject()
           .put("appMode", "EXT-DEV")                   // "PROD" for real payments
           .put("demoAppKey", "<YOUR_EXT_DEV_APP_KEY>")
           .put("prodAppKey", "<YOUR_PROD_APP_KEY>")    // the SDK requires this field in every mode
           .put("merchantName", "<MERCHANT_NAME>")
           .put("userName", "<USER_ID>")
           .put("currencyCode", "INR")
           .put("captureSignature", "false")
           .put("prepareDevice", "false");
   RazorpayAPI.initialize(this, REQUEST_CODE_INITIALIZE, request);
   ```
4. **Take a payment:**

   ```java
   JSONObject references = new JSONObject().put("reference1", "<UNIQUE_ORDER_ID>");
   JSONObject request = new JSONObject()
           .put("amount", 100.00)
           .put("options", new JSONObject().put("references", references));
   RazorpayAPI.pay(this, REQUEST_CODE_PAY, request);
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

A complete, runnable version of this is the [Android native sample](samples/android-native). Every API, the payment result, the error codes and going live are covered in the [integration guide](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds).

## Requirements

* A Razorpay POS device, or an Android phone with the Razorpay POS App installed (the SDK does not install it)
* Android 5.0 (API 21) or higher
* An EXT-DEV app key to test; a production app key to go live
* An internet connection on the device

## What is in this repository

| Folder | Contents |
|---|---|
| [`releases/`](releases/README.md) | The SDK binary (`.aar`), with its checksum |
| [`samples/android-native/`](samples/android-native) | **Start here.** Smallest working Android app |
| [`CHANGELOG.md`](CHANGELOG.md) | What changed in each SDK version |
| [`CONTRIBUTING.md`](CONTRIBUTING.md), [`SECURITY.md`](SECURITY.md) | How to propose a change, and how to report a vulnerability |

## Versions

The current version is **4.01**; the file is in [`releases/`](releases/README.md). See the [changelog](CHANGELOG.md).

## Environments

| `appMode` | Use it for | Key the SDK sends |
|---|---|---|
| `EXT-DEV` | Testing and development | `demoAppKey` |
| `PROD` | Real payments | `prodAppKey` |

Test your integration in `EXT-DEV` first. When Razorpay POS has verified it, switch `appMode` to `PROD` and use your production key. See [Initialize the SDK](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#initialize-the-sdk) and [Go live](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#go-live) in the integration guide.

## Error codes

Error codes start with `RZP_` (Razorpay POS server and payment gateway) or `RZPCLI_` (the SDK). See [Error codes](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#error-codes) in the integration guide.

> **Note:** a few error codes may come with the prefix `EZETAP_` or `EZECLI_`. They have the same digits and meaning as the `RZP_` and `RZPCLI_` codes (`EZETAP_1000008` is the same error as `RZP_1000008`), so handle both forms.

## Support

Integration questions: email **pos-integrations@razorpay.com**, or open an issue.

Security problems: do not open an issue; follow [SECURITY.md](SECURITY.md).

## License

MIT Licensed. See [LICENSE](LICENSE).
