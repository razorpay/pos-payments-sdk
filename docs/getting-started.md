# Getting started

This page explains what the SDK is, how a payment flows through it, how to add it to an Android project and how to make your first call. It describes SDK version **3.13**, the latest release.

## What the SDK is

The Razorpay POS SDK is an Android library (`.aar`). It lets an app that you already have, for sales or collections, accept payments on a Razorpay POS device: card, UPI, QR code, wallet, cash, cheque and remote pay.

Why use it:

- One integration covers all payment modes that are enabled for your merchant account. A single `pay` call can offer all of them.
- Your app stays the single place for your business process and for payments.
- New payment modes are added on the Razorpay POS side. You do not have to change your integration for each of them.

Besides payments, the SDK can void a payment, fetch the details or the history of payments, send an e-receipt to the customer, print a receipt on devices that have a printer, and check for an incomplete payment.

The SDK supports Android 5.0 (API 21) and higher. The reason is PCI DSS compliance. The library itself declares `minSdkVersion 15`, so it also merges into projects whose `minSdk` is between 15 and 20, but devices below Android 5.0 are not supported.

## How it works

```
Your app  -->  SDK (.aar)  -->  Razorpay POS Service App  -->  card reader + Razorpay servers
   ^                                        |
   +---------- result in onActivityResult --+
```

1. Your app includes the SDK and calls a method on the `EzeAPI` class, for example `EzeAPI.pay(...)`.
2. The SDK checks that the **Razorpay POS Service App** is installed on the device and starts it. If it is not installed, the SDK starts its install flow. The related error codes are `EZECLI_323002` to `EZECLI_323005`, `EZECLI_323020` and `EZECLI_323021` (see [Error codes](errors.md)).
3. The Service App talks to the card reader (for card payments) and to the Razorpay POS servers, guides the user through the payment and works out the final status.
4. The SDK returns that status to your app, in `onActivityResult` of the Activity that made the call.

The Service App, not the SDK, talks to the card reader.

## Prerequisites

You need:

1. An Android development environment.
2. An Android device that can connect to the internet. For card payments, a Razorpay POS device (your demo device while you test).
3. An **app key** for your merchant account: a demo key to test and, later, a production key. See "Get demo access" below.
4. The SDK file, from [`releases/`](../releases/README.md): [`razorpay-pos-sdk-3.13.aar`](../releases/3.13/razorpay-pos-sdk-3.13.aar).

### Get demo access

Start with the demo environment, check your flows and use cases there, and only then move to production.

To get a demo account, email **pos-integrations@razorpay.com**. Send:

- your organisation name,
- your organisation address,
- a contact number and e-mail address.

If you plan to accept card payments, say so in the same message so that a demo device can be arranged.

You then receive:

- an application (app) key for the SDK,
- credentials for the demo portal, `https://demo.ezetap.com/portal/login/`,
- a demo device, if you accept card payments.

## Install the SDK

1. Copy `razorpay-pos-sdk-3.13.aar` into the `libs` folder of your app module (`app/libs/`).
2. Tell Gradle to look in that folder, and add the library and its one dependency:

```gradle
// app/build.gradle
repositories {
    flatDir {
        dirs 'libs'
    }
}

dependencies {
    implementation(name: 'razorpay-pos-sdk-3.13', ext: 'aar')
    implementation 'androidx.core:core:1.9.0'   // or newer
}
```

If your project declares repositories centrally with `repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)`, put the `flatDir` block in `settings.gradle` under `dependencyResolutionManagement { repositories { ... } }` and use the path `app/libs`.

In the Gradle Kotlin DSL the dependency line is `implementation(mapOf("name" to "razorpay-pos-sdk-3.13", "ext" to "aar"))`.

Two points to know:

- **An `.aar` added through `flatDir` does not bring its own dependencies.** SDK 3.13 uses `androidx.core` (`ActivityCompat`, `ContextCompat`, `FileProvider`), so add it yourself as shown. Your app must use AndroidX (`android.useAndroidX=true`).
- **The Cordova classes are not needed for a native app.** `org.apache.cordova.*` is referenced only by `com.eze.api.EzeAPIPlugin`, the Cordova bridge class. Plain native apps never load it. See [Cordova](platforms/cordova.md) if you use Cordova.

### What the AAR already adds to your manifest

The manifest inside the AAR is merged into your app automatically. For SDK 3.x you do **not** have to add the file provider, create `provider_paths.xml`, declare the SDK activity, request the storage permissions or add the support library by hand. The old instructions for this are obsolete.

What the merged manifest of 3.13 contains:

| Item | Value |
|---|---|
| Activity | `com.eze.api.EzeAPIActivity`, translucent full-screen theme, `configChanges="orientation\|keyboardHidden\|keyboard\|screenSize\|locale"` |
| File provider | `com.ezetap.sdk.EzetapFileProvider`, authority `${applicationId}.EzetapFileProvider`, `exported="false"`, `grantUriPermissions="true"` |
| Provider paths | `res/xml/provider_paths.xml` (shipped in the AAR): a `files-path` and an `external-path`, both named `razorpay-download`, `path="."` |
| Package visibility | `<queries>` for `com.ezetap.service`, `com.ezetap.service.demo`, `com.ezetap.service.prod` and `com.ezetap.service.rzp` (the Service App packages; needed on Android 11 and higher) |
| Permissions | `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `READ_EXTERNAL_STORAGE` (`maxSdkVersion` 32), `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion` 32) |
| Application attributes | `allowBackup="false"`, `requestLegacyExternalStorage="true"`, `supportsRtl="true"` |
| SDK levels | `minSdkVersion` 15, `targetSdkVersion` 33 |

Things that can still need a change in your own manifest:

- If your `<application>` sets `android:allowBackup="true"`, the manifest merger reports a conflict with the AAR's `false`. Set yours to `false`, or add `tools:replace="android:allowBackup"`.
- If your `<application>` element uses a `tools:node` attribute, set it to `merge` so that the SDK entries are merged.

The names `EzeAPI`, `EzeAPIActivity` and `EzetapFileProvider` are the real class names inside the library. See [Naming](naming.md).

## The calling convention

Every SDK call has the same shape:

```java
EzeAPI.<method>(activity, requestCode, requestObject);
```

| Argument | Meaning |
|---|---|
| `activity` | The calling `Activity`. The parameter type is `Context`, but the SDK casts it to `Activity`: **always pass an Activity**. The result is delivered to this Activity's `onActivityResult`. |
| `requestCode` | An integer you choose. It comes back unchanged in `onActivityResult`. Use a different value for every call, so that you can tell the results apart. |
| `requestObject` | A `JSONObject` with the call's parameters. A few calls take a `String` (for example a transaction id) or nothing instead. Each page of this documentation shows the exact form. |

If `EzeAPIActivity` is missing from the merged manifest, the SDK shows a message and nothing else happens. With the AAR's own manifest merged this does not occur.

All calls are asynchronous. They return at once and the answer arrives later in `onActivityResult`.

### The result

In `onActivityResult(int requestCode, int resultCode, Intent data)`:

- `resultCode` is `Activity.RESULT_OK` for success and `Activity.RESULT_CANCELED` for failure.
- `data.getStringExtra("response")` is a JSON string, the **response envelope**.

The envelope always has these fields:

| Field | Meaning |
|---|---|
| `status` | `"success"` or `"fail"`. |
| `result` | An object with the data of a successful call. The content depends on the call; each page describes it. |
| `error` | `""` on success. On failure an object with `code` and `message`. |

Success:

```json
{
    "status": "success",
    "error": "",
    "result": { }
}
```

Failure:

```json
{
    "status": "fail",
    "error": {
        "code": "EZETAP_XXXX",
        "message": "Transaction failed with some error"
    }
}
```

For a failure, use the `code` to decide what to do and show the `message` to the user. Do not match on message text: it can change. All codes are listed in [Error codes](errors.md). A sample card payment success response is on the [Pay](payments/pay.md) page.

## A minimal end-to-end example

Initialize once, then take a payment, then read the result. The request fields are explained in [Initialize](initialize.md) and [Pay](payments/pay.md).

```java
public class CheckoutActivity extends Activity {

    private static final int REQUEST_CODE_INITIALIZE = 10001;
    private static final int REQUEST_CODE_PAY = 10015;

    private void initializeSdk() throws JSONException {
        JSONObject request = new JSONObject();
        request.put("appMode", "DEMO");                        // "PROD" for real payments
        request.put("demoAppKey", "<YOUR_DEMO_APP_KEY>");
        request.put("prodAppKey", "<YOUR_PROD_APP_KEY>");      // required in every mode, see Initialize
        request.put("merchantName", "<MERCHANT_NAME>");
        request.put("userName", "<USER_ID>");                  // for example the user's mobile number
        request.put("currencyCode", "INR");
        request.put("captureSignature", "false");
        request.put("prepareDevice", "false");
        EzeAPI.initialize(this, REQUEST_CODE_INITIALIZE, request);
    }

    private void takePayment() throws JSONException {
        JSONObject references = new JSONObject();
        references.put("reference1", "<UNIQUE_ORDER_ID>");

        JSONObject options = new JSONObject();
        options.put("references", references);

        JSONObject request = new JSONObject();
        request.put("amount", 100.00);
        request.put("options", options);
        EzeAPI.pay(this, REQUEST_CODE_PAY, request);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data == null || !data.hasExtra("response")) {
            return;
        }
        try {
            JSONObject response = new JSONObject(data.getStringExtra("response"));
            if (resultCode == RESULT_OK) {
                if (requestCode == REQUEST_CODE_INITIALIZE) {
                    // The SDK is ready: you can now call pay.
                } else if (requestCode == REQUEST_CODE_PAY) {
                    JSONObject txn = response.getJSONObject("result").getJSONObject("txn");
                    String txnId = txn.getString("txnId");
                    String status = txn.getString("status");   // "AUTHORIZED" when paid
                }
            } else {
                JSONObject error = response.getJSONObject("error");
                String code = error.getString("code");
                String message = error.getString("message");
            }
        } catch (JSONException e) {
            // The response was not valid JSON.
        }
    }
}
```

The calls above use `this` as the Activity. Keep `txnId`: you need it to [void](operations/void-payment.md) a payment, [send](operations/send-receipt.md) or [print](operations/print-receipt.md) a receipt.

## Next steps

1. [Initialize](initialize.md): all fields, and what `appMode`, the app keys and `playStoreHosting` do.
2. [Pay](payments/pay.md), or the page for one payment mode: [card](payments/card.md), [UPI](payments/upi.md), [QR code](payments/qr-code.md), [wallet](payments/wallet.md), [cash](payments/cash.md), [cheque](payments/cheque.md), [remote pay](payments/remote-pay.md).
3. [Handling failures](guides/handling-failures.md) and [Error codes](errors.md).
4. [After the payment](guides/post-payment.md).
5. [Testing](testing.md) and [Go live](go-live.md).

Looking for one method? See the [API reference](api-reference.md).
