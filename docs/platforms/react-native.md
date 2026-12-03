# React Native

Use this page if your app is built with React Native. The wrapper works on **Android only**: the SDK has no iOS version.

## What it is

`react-native-razorpay-pos-sdk` is a React Native wrapper around the SDK. It exposes the SDK calls as functions that return a Promise, and it bundles the SDK file (`razorpay-pos-sdk-3.13.aar`). The source is in [`packages/react-native-razorpay-pos-sdk`](../../packages/react-native-razorpay-pos-sdk/), and a working app is in [`samples/react-native`](../../samples/react-native/).

> **Status.** The package is **not published to npm**: use it from this repository, as described in the package README. This wrapper has not yet been built or tested on a device. See [Naming](../naming.md) for the names the wrapper had before.

The full installation steps, the table of methods, the Promise behaviour and the known limitations are in the [package README](../../packages/react-native-razorpay-pos-sdk/README.md). This page gives the picture.

## Install

Add the package from this repository to your app's `package.json` with a `file:` path, run `npm install`, and add the plugin folder to `metro.config.js` so that Metro can find it. React Native 0.60 and later links the Android module automatically. The package README has the exact lines, and the steps for manual linking.

Your Android build also needs:

- AndroidX (`android.useAndroidX=true`),
- `tools:replace="android:allowBackup"` on `<application>`, because the SDK manifest sets `allowBackup="false"`,
- the Android Gradle Plugin 3.5.4 or newer, because the SDK manifest uses `<queries>`.

The SDK manifest is merged automatically, as for a native app: see [Getting started](../getting-started.md#what-the-aar-already-adds-to-your-manifest).

## Use

Every method takes its request as a **JSON string** and returns a Promise that resolves with the SDK's response, also a JSON string:

```javascript
import RNRazorpayPosSdk from 'react-native-razorpay-pos-sdk';

const initResponse = await RNRazorpayPosSdk.initialize(JSON.stringify({
  appMode: 'DEMO',
  demoAppKey: '<YOUR_DEMO_APP_KEY>',
  prodAppKey: '<YOUR_PROD_APP_KEY>',
  merchantName: '<MERCHANT_NAME>',
  userName: '<USER_ID>',
  currencyCode: 'INR',
  captureSignature: 'false',
  prepareDevice: 'false',
}));
const init = JSON.parse(initResponse);   // { status: 'success' | 'fail', result, error }

const payResponse = await RNRazorpayPosSdk.pay(JSON.stringify({
  amount: 100.0,
  options: { references: { reference1: '<UNIQUE_ORDER_ID>' } },
}));
const pay = JSON.parse(payResponse);
if (pay.status === 'success' && pay.result.txn.status === 'AUTHORIZED') {
  // paid
}
```

Passing an object instead of a string does not work: use `JSON.stringify`.

The request and response fields are the ones on the pages of this documentation: [Initialize](../initialize.md), [Pay](../payments/pay.md) and so on.

## Which calls exist

The wrapper exposes: `initialize`, `prepareDevice`, `pay`, `brandEMITransaction`, `normalEMITransaction`, `preAuth`, `confirmPreAuth`, `releasePreAuth`, `sendReceipt`, `serviceRequest`, `searchTransaction`, `getTransaction`, `checkForIncompleteTransaction`, `voidTransaction`, `printReceipt`, `printBitmap`, `attachSignature`, `stopPayment` and `close`.

It does **not** expose `cardTransaction`, `cashTransaction`, `walletTransaction`, `chequeTransaction`, `upiTransaction`, `remotePayment`, `qrCodeTransaction`, `checkForUpdates` or `getCardInfo`. Use `pay` instead, and choose the mode with `options.paymentMode` (see the notes on the [Pay](../payments/pay.md#notes) page).

`printBitmap()` prints a screenshot of whatever is on screen: do not call it while sensitive data is visible.

## Notes

- A Promise resolves when the SDK answers, **including** when the operation failed. Check `status` and `error.code` in the JSON. It rejects when the request is not valid JSON, when there is no foreground activity, or when the user leaves the SDK screen without an answer.
- The SDK class names inside the wrapper (`com.eze.api.EzeAPI`) keep their original names: see [Naming](../naming.md).
