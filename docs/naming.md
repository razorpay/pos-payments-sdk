# Naming: why do some names still say Eze or Ezetap?

The SDK was first built and released under the name **Ezetap**. The product is now called **Razorpay POS**. The documentation, the samples and the file names in this repository use the new name.

From SDK 4.01 the class you call has the Razorpay name. Other names are fixed inside the compiled library, inside the apps installed on the devices, or on the Razorpay POS servers, and cannot be renamed without breaking the apps that already use the SDK. Those names are part of the SDK's API. **Use them exactly as written, and treat them as stable.**

## The class you call

| Class | Status |
|---|---|
| `com.eze.api.RazorpayAPI` | The class to use from 4.01. Every call is `RazorpayAPI.<method>(...)`. See the [API reference](api-reference.md) |
| `com.eze.api.EzeAPI` | Deprecated alias of `RazorpayAPI`. It has the same methods with the same signatures and forwards every call, so code written for earlier versions compiles and works unchanged; your compiler may show a deprecation warning. To move, change the import to `import com.eze.api.RazorpayAPI;` and replace `EzeAPI.` with `RazorpayAPI.` |

## Names you must keep using

| Name | Where you meet it | Why it stays |
|---|---|---|
| `com.eze.api.EzeAPIActivity` | The merged manifest | The activity class inside the library |
| `com.eze.api.EzeAPIConstants`, `com.ezetap.sdk.EzeConstants`, and the rest of the packages `com.eze.api` and `com.ezetap.sdk` | Stack traces, ProGuard rules | The package and class names inside the library |
| `com.ezetap.service.demo`, `com.ezetap.service.prod`, `com.ezetap.service.rzp` | `<queries>` in the merged manifest, and the app list on the device | The package ids of the Razorpay POS App on the devices. See below |
| `<package>.EZESERV` | The intent that the SDK sends to the POS App | The action name the POS App answers to |
| `appKey`, `demoAppKey`, `prodAppKey`, `appMode`, `jsonReqData`, `txnId`, `response` and the other field and extra names | Your request and response JSON, and the intent extra `response` | The names the SDK and the POS App read and write |
| `demo.ezetap.com`, `www.ezetap.com`, `sandbox.ezetap.com` (and other `*.ezetap.com` hosts) | The demo portal, the production endpoints | These are live hostnames. They keep working under these names |

### The POS App package ids

The Razorpay POS App is the app on the device that processes the payment. It is installed under one of these package ids:

| Package id | Used for |
|---|---|
| `com.ezetap.service.demo` | The demo (testing) POS App |
| `com.ezetap.service.prod` | The production POS App |
| `com.ezetap.service.rzp` | The POS App installed from Google Play, for phones |

The SDK's manifest lists these ids in `<queries>`, so that the SDK can see the POS App on Android 11 and higher. The SDK chooses between them as described in [Initialize](initialize.md#demo-and-prod).

## Names that changed

| Before | Now |
|---|---|
| The repository `ezetap/android-payments-sdk` | `razorpay/pos-payments-sdk` |
| SDK files `ezetapandroidsdk_<version>.aar` and `ezetapandroidsdk-<version>.aar` | `razorpay-pos-payments-sdk-<version>.aar` from 4.01; 3.x files were named `razorpay-pos-sdk-<version>.aar`. See [`releases/`](../releases/README.md) |
| The class `com.eze.api.EzeAPI` | `com.eze.api.RazorpayAPI` from 4.01. `EzeAPI` remains as a deprecated alias (see above) |
| Error codes `EZETAP_0000xxx`, `EZETAP_1000xxx`, `EZECLI_3230xx` and `ERROR_323024` | `RZP_0000xxx`, `RZP_1000xxx` and `RZPCLI_3230xx` from 4.01, with the same digits. See [Error codes](errors.md) |
| The product names "Ezetap SDK" and "Ezetap Service Application" | "Razorpay POS SDK" and "Razorpay POS App" |
| Sample app id | `com.razorpay.pos.sdk.sample`. See the [sample](../samples/android-native/) |
| The partner documentation portal | The pages in this `docs/` folder |
| Support and sales addresses at the former company domain | pos-integrations@razorpay.com |

## Where you will still see the old names

- In the merged `AndroidManifest.xml` of your app: `EzeAPIActivity`.
- In your code: the package `com.eze.api` (`import com.eze.api.RazorpayAPI;`), and `EzeAPI` until you move to `RazorpayAPI`.
- In Logcat and stack traces: `com.eze.api.*`, `com.ezetap.sdk.*`.
- In the error codes.
- On the device: the POS App packages `com.ezetap.service.*`.
- In the text of some server error messages, which can still mention the former product name.
- In the text of some SDK messages, which call the Razorpay POS App the "service app" (for example the message of `RZPCLI_323003`, and the title of the dialog "Razorpay POS Service App Required"). The messages are part of the SDK library, so this documentation quotes them as they are.

None of this affects how the SDK works.
