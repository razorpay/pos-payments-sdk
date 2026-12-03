# Android native sample

The smallest working integration of the Razorpay POS SDK. Start here.

It shows the whole flow in three short classes:

| File | What it does |
|---|---|
| [`PosSdk.java`](app/src/main/java/com/razorpay/pos/sdk/sample/PosSdk.java) | Builds each JSON request and calls the SDK (`initialize`, `pay`, `getTransaction`, `voidTransaction`, `printReceipt`, `close`) |
| [`SdkResult.java`](app/src/main/java/com/razorpay/pos/sdk/sample/SdkResult.java) | Reads the `response` the SDK returns and checks that a payment is `AUTHORIZED` |
| [`MainActivity.java`](app/src/main/java/com/razorpay/pos/sdk/sample/MainActivity.java) | Six buttons and `onActivityResult` |

## Run it

1. Copy `local.properties.example` to `local.properties` and fill in your keys. This file is git-ignored; never commit keys.
2. Open the folder in Android Studio (or run `./gradlew :app:assembleDebug`).
3. Install on a Razorpay POS device (or an Android phone that has the Razorpay POS App; the SDK does not install it) and tap the buttons in order: **Initialize**, **Pay**, then the rest.

The sample uses the AAR from this repository's [`releases/4.01`](../../releases/4.01) folder (see `app/build.gradle`). If you copy the sample elsewhere, put `razorpay-pos-payments-sdk-4.01.aar` into `app/libs` and use `implementation files('libs/razorpay-pos-payments-sdk-4.01.aar')`, as in the [quick start](../../README.md#quick-start-native-android).

## Things worth copying into your own app

* **One dependency line.** The SDK needs no other library, so `app/build.gradle` adds only the AAR.
* **No manifest work.** The AAR's manifest is merged automatically: `EzeAPIActivity`, the permissions and the `<queries>` for the POS App all come with it.
* **One request code per call**, so `onActivityResult` can tell the answers apart.
* **A payment is paid only when the transaction status is `AUTHORIZED`**, not merely when the call returned `RESULT_OK`. See `SdkResult.isAuthorized()`.
* **`reference1` must be unique** for every payment; it is how you look the payment up later.

## Environments

`pos.appMode` in `local.properties`: `EXT-DEV` for testing (the SDK sends your EXT-DEV app key, from `pos.demoAppKey`), `PROD` for real payments (it sends your production app key). The SDK requires the `prodAppKey` field in every mode, so while you only have an EXT-DEV key the sample repeats it there. Details: [Initialize the SDK](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#initialize-the-sdk) and [Go live](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#go-live) in the integration guide.

## Status

Built successfully with Android Gradle Plugin 7.4.2, Gradle 7.5.1 and JDK 17 against SDK 4.01. **Not yet run on a device.**

The sample's `minSdk` is 23 (Android 6.0), following Razorpay's mobile app guidance. The SDK itself supports older devices, so your own app can use a lower `minSdk`.
