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

1. **Get credentials.** Ask Razorpay POS for a demo app key (testing) and, later, a production app key.
2. **Add the SDK.** Download [`razorpay-pos-payments-sdk-4.01.aar`](releases/4.01/razorpay-pos-payments-sdk-4.01.aar) into your app's `libs/` folder and add:

   ```gradle
   // settings.gradle or the project's build.gradle
   repositories { flatDir { dirs 'libs' } }

   // app/build.gradle
   dependencies {
       implementation(name: 'razorpay-pos-payments-sdk-4.01', ext: 'aar')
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
* A demo app key to test; a production app key to go live
* An internet connection on the device

## What is in this repository

| Folder | Contents |
|---|---|
| [`releases/`](releases/README.md) | The SDK binary (`.aar`), with its checksum |
| [`samples/android-native/`](samples/android-native) | **Start here.** Smallest working Android app |
| [`CHANGELOG.md`](CHANGELOG.md) | What changed in each SDK version |
| [`CONTRIBUTING.md`](CONTRIBUTING.md), [`SECURITY.md`](SECURITY.md) | How to propose a change, and how to report a vulnerability |

## Versions

The current version is **4.01**; the file is in [`releases/`](releases/README.md). Upgrading from 3.x: replace the `.aar` and update the file name in your Gradle dependency. Code that calls `EzeAPI` keeps working, but the SDK no longer installs the POS App. See the [changelog](CHANGELOG.md).

## Environments

| `appMode` | Use it for | Key the SDK sends |
|---|---|---|
| `DEMO` | Testing and development | `demoAppKey` |
| `PROD` | Real payments | `prodAppKey` |

Test your integration in `DEMO` first. When Razorpay POS has verified it, switch `appMode` to `PROD` and use your production key. See [Initialize the SDK](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#initialize-the-sdk) and [Go live](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#go-live) in the integration guide.

## Why do some names still say "Eze" or "Ezetap"?

The SDK was originally built under the Ezetap name. From 4.01 the class you call is `com.eze.api.RazorpayAPI`. The former class, `com.eze.api.EzeAPI`, is still in the library as a deprecated alias that forwards every call, so existing code keeps working; use `RazorpayAPI` in new code. A few names keep their original form because changing them would break existing apps: the packages `com.eze.api` and `com.ezetap.sdk`, the SDK activity `EzeAPIActivity`, and the Razorpay POS App ids `com.ezetap.service.*`. Your code must use those names as they are. From 4.01 the error codes start with `RZP_` and `RZPCLI_`. Everything else - documentation, samples, file names - uses the Razorpay name.

## Support

Integration questions: email **pos-integrations@razorpay.com**, or open an issue.

Security problems: do not open an issue; follow [SECURITY.md](SECURITY.md).

## License

MIT Licensed. See [LICENSE](LICENSE).
