# Cordova

Use this page if your app is a hybrid app built with Apache Cordova on Android. The Cordova bridge is **inside the SDK**. You do not build a plugin yourself.

## How it works

The SDK library contains a Cordova plugin class, `com.eze.api.EzeAPIPlugin`. Your JavaScript calls it with `cordova.exec`. The plugin starts the same SDK activity that a native app uses, and returns the SDK response to your JavaScript callbacks.

```
JavaScript  -->  cordova.exec("EzeAPIPlugin", action, [request])  -->  SDK  -->  Razorpay POS Service App
     ^                                                                                      |
     +------------------------------ response string ---------------------------------------+
```

The request and response formats are the same as for a native app. Use the pages for each call ([Pay](../payments/pay.md), [Card](../payments/card.md), and so on) and replace the Java call with `cordova.exec`.

## Set up

1. **Add the library.** Copy `razorpay-pos-sdk-3.13.aar` from [`releases/3.13`](../../releases/3.13) to your Android project's `libs` folder, and add the dependencies as in [Getting started](../getting-started.md#install-the-sdk): the `flatDir` repository, `implementation(name: 'razorpay-pos-sdk-3.13', ext: 'aar')` and `implementation 'androidx.core:core:1.9.0'` (or newer). Your Android project must use AndroidX.
2. **Register the plugin** in your project's `res/xml/config.xml`:

   ```xml
   <feature name="EzeAPIPlugin">
       <param name="android-package" value="com.eze.api.EzeAPIPlugin" />
   </feature>
   ```

   The AAR also contains a `res/xml/config.xml`, but it is a sample ("Hello Cordova") file. Your project's own `config.xml` takes precedence over it, so the entry above has to be in yours.
3. **Cordova itself comes from your project.** `EzeAPIPlugin` extends `CordovaPlugin` and uses `CallbackContext`, which your Cordova Android platform supplies. The SDK does not bundle Cordova.
4. **Nothing else in the manifest.** The activity, the file provider, the permissions and the `<queries>` come with the AAR: see [Getting started](../getting-started.md#what-the-aar-already-adds-to-your-manifest). Steps from earlier SDK versions (add the support library v4, copy a provider block, create `provider_paths.xml`) do not apply to SDK 3.x.

## Call the SDK

```javascript
cordova.exec(successCallback, failureCallback, "EzeAPIPlugin", "<action>", [request]);
```

- `<action>` is one of the action names below.
- `request` is the request object, in an array of one element. For the calls that take a transaction id (`voidtransaction`, `printReceipt`) the element is the id: `["<transactionId>"]`. Calls without input use `[]`.
- Both callbacks receive the response **as a string**. Parse it with `JSON.parse`.

Example: initialize, then pay.

```javascript
var initRequest = {
    appMode: "DEMO",
    demoAppKey: "<YOUR_DEMO_APP_KEY>",
    prodAppKey: "<YOUR_PROD_APP_KEY>",
    merchantName: "<MERCHANT_NAME>",
    userName: "<USER_ID>",
    currencyCode: "INR",
    captureSignature: "false",
    prepareDevice: "false"
};

cordova.exec(
    function (response) {
        var json = JSON.parse(response);          // { status: "success", result: {...} }
        takePayment();
    },
    function (response) {
        var json = JSON.parse(response);          // { status: "fail", error: { code, message } }
    },
    "EzeAPIPlugin", "initialize", [initRequest]);

function takePayment() {
    var payRequest = {
        amount: 100.00,
        options: { references: { reference1: "<UNIQUE_ORDER_ID>" } }
    };
    cordova.exec(onSuccess, onFailure, "EzeAPIPlugin", "pay", [payRequest]);
}

function onSuccess(response) {
    var txn = JSON.parse(response).result.txn;    // txn.txnId, txn.status
}
```

### Results and errors

- When the SDK returns success (`RESULT_OK` in a native app), your `successCallback` is called with the response string.
- When it returns failure (`RESULT_CANCELED`), your `failureCallback` is called with the response string. It has the usual `error.code` and `error.message`.
- If the SDK gives no response at all, the bridge builds its own failure string. In that string the error fields are named `ERROR_CODE` and `ERROR_MESSAGE` (upper case), not `code` and `message`. Handle both spellings.

## Actions

The action name is not case sensitive. Most are the name of the `EzeAPI` method. These differ:

| Cordova action | `EzeAPI` method |
|---|---|
| `displayTransactionList` | `displayTransactionHistory` |
| `normalEMI` | `normalEMITransaction` |
| `brandEMI` | `brandEMITransaction` |
| `onlineRefund` | `refundTransaction` |
| `acknowledgeNotification` | `acknowledgeToNotification` |
| `dqrDeviceLinking` | `dqrDeviceLinkage` |

The same name as the method: `initialize`, `deviceLogin`, `prepareDevice`, `getCardInfo`, `sendReceipt`, `walletTransaction`, `chequeTransaction`, `cardTransaction`, `cashTransaction`, `upiTransaction`, `qrCodeTransaction`, `remotePayment`, `pay`, `searchTransaction`, `getTransaction`, `checkForIncompleteTransaction`, `voidTransaction`, `attachSignature`, `checkForUpdates`, `printReceipt`, `printBitmap`, `close`, `serviceRequest`, `scanBarcode`, `loadBalance`, `updateBalance`, `requestBalance`, `resetPWD`, `preAuth`, `confirmPreAuth`, `releasePreAuth`, `stopPayment`, `updateSetting`, `getLoginResponse`, `getDeviceInfo`, `subscribeToTopics`, `unSubscribeToTopics`, `installApk`.

There is no action named `update`: to check for updates use `checkForUpdates`. The full list of methods, and which are documented, is in the [API reference](../api-reference.md).

## Sample

[`samples/cordova`](../../samples/cordova/) is a complete Android project with a Cordova page that calls the plugin (`assets/www/js/pos-sdk-helper.js`). It is a legacy-style sample, built on Cordova-Android 4.1.1; read its README before you use it.

## Notes

- The class name `com.eze.api.EzeAPIPlugin` and the bridge name `EzeAPIPlugin` are part of the SDK library and keep their original names. See [Naming](../naming.md).
- Sample defaults such as `<access origin="*"/>` and `loglevel DEBUG` in `config.xml` are not for production.
- Building the plugin by hand from a jar file is obsolete: the plugin is part of the AAR.
