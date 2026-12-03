# Changelog

All notable changes to the released SDK versions. Dates are the dates each version was first published. Versions without published release notes list only what is known.

## 4.01 - 2026-12-03

### Changed
- Error codes now start with `RZP_` (server codes, formerly `EZETAP_`) and `RZPCLI_` (SDK codes, formerly `EZECLI_`, and `ERROR_323024`). The digits are unchanged: `EZETAP_1000008` is now `RZP_1000008` and `EZECLI_323049` is `RZPCLI_323049`. The `EzetapErrors` constants return the new codes. See [Error codes](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#error-codes).
- The class to call is now `com.eze.api.RazorpayAPI`, with the same methods and signatures as `EzeAPI`. `com.eze.api.EzeAPI` remains as a deprecated alias that forwards every call, so existing code compiles and works unchanged; use `RazorpayAPI` in new code. Package names (`com.eze.api`, `com.ezetap.sdk`) and the Razorpay POS App ids (`com.ezetap.service.*`) are unchanged.
- The file is now named `razorpay-pos-payments-sdk-4.01.aar`.
- Built for Android 14 (API 34). The minimum SDK level is still 15.
- The Razorpay POS App must already be installed on the device. If it is missing, the call now ends with an error instead of waiting: new error `RZPCLI_323049` ("Razorpay POS App is not installed on this device"). On a phone with `playStoreHosting` set to `true`, the SDK first shows a dialog that opens the POS App's page on Google Play; if the user cancels it, the call returns `RZPCLI_323003`. See [SDK errors](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#sdk-errors).
- The SDK no longer writes request or response data, app keys, passwords or session cookies to Logcat.
- The SDK no longer needs `androidx.core`.

### Added
- Methods `checkPrinterStatus`, `dqrTransaction`, `getSoundBoxDeviceInfo`, `initializeSDK`, `invokeBatteryOptimizations`, `printPendingSQRChargeSlips`, `showAllEmiByRazorPay` and `updateSession`, and error codes `RZPCLI_323044` to `RZPCLI_323049`. See the [integration guide](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds) and its [error codes](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds#error-codes).

### Removed
- `printBitmap` no longer accepts `imageType` `WEBP`; use `PNG` or `JPEG`.
- The SDK no longer downloads, installs or updates the Razorpay POS App. `checkForUpdates` and `installApk` are removed, and so are the file provider (`EzetapFileProvider` and its `provider_paths` resource) and the storage permissions. If your manifest declares `com.ezetap.sdk.EzetapFileProvider` from older instructions, remove it. The install-related error constants stay in `EzetapErrors`, deprecated, so existing code still compiles.

### Fixed
- The SDK keeps its settings, including the app key, in the app's no-backup storage, so they are never included in Android backups or device transfers, whatever the app's `android:allowBackup` setting. It no longer stores the login response.
- The SDK ships its own R8 rule, so minified release builds no longer fail when the app keeps the SDK's classes (for example `-keep class com.eze.** { *; }`).
- The SDK's manifest no longer sets `android:allowBackup`, `android:label` or `android:supportsRtl` on your app, so it merges into new Android Studio projects without changes.
- Calls that fail validation (for example an empty `captureSignature`, or `prepareDevice` with a custom login) no longer go on to open the POS App after returning the error.
- Balance calls now return an error when the POS App is not installed.

### Repository
- The step-by-step guides, API reference and error codes moved to the [integration guide](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds). This repository keeps the SDK, the sample app and the quick start in the README.
- This repository now covers the native Android SDK only: samples, wrappers and guides for other frameworks were removed. Binaries of earlier versions were removed too; 4.01 is the only version published here.

## 3.13 - 2023-10-19
- New error code `EZECLI_323037`.
- Fix: POS App closing when the app is minimised.

## 3.9 - 2023-07-14
- Support for login with device serial number (`deviceLogin`).

## 3.8.1 - 2023-07-10
- Removed the download of the POS App (code and flag) from the Razorpay server.

## 3.7 - 2023-06-01
- UI enhancements with Razorpay branding.
- Support for Android 13.

## 3.6 - 2023-04-11
- Added the CardInfo API (`getCardInfo`).
- Fixed `Nonce_not_found` error.
- Added Play Store POS App download support.

## 2.31 - 2022-09-29 (archived)
- Uploaded 2022-09-29 ("uploading v2.31"); manifest permissions updated 2022-10-06.

## 2.29 - 2022-11-28 (archived)
- No release notes were published for this version.

## 2.25 - 2021-04-21 (archived)
- Commit "SDK 2.25 added" (2021-04-21), followed by "App installation and permission fixes".

## 2.22 - 2020-12-09 (archived)
- No release notes were published for this version.

## 2.21 - 2020-10-07 (archived)
- Commit "SDK 2.21 with preAuth" (adds pre-authorisation).

## 2.20 - 2020-09-08 (archived)
- Commit "SDK 2.20 with Txn detail fixes".

## 2.19 - 2020-06-29 (archived)
- Commit "SDK with Android 10 support and SDK fixes in SDK 2.19".

## 2.18 - 2020-01-16 (archived)
- Commit "2.18 aar file added"; "Brand EMI keys for Txn history added".

## 2.17 - 2019-11-25 (archived)
- No release notes were published for this version.

## 2.16 - 2019-09-19 (archived)
- No release notes were published for this version.

## 2.13 - 2019-06-06 (archived)
- No release notes were published for this version.

## 2.12 - 2019-06-03 (archived)
- No release notes were published for this version.

## 2.11 - 2019-05-28 (archived)
- Commit "2_11 SDK added with fixes".

## 2.10 - 2019-05-27 (archived)
- Published 2019-05-27; no release notes.

## 2.9 - 2019-04-08 (archived)
- No release notes were published for this version.

## 2.8 - 2019-03-25 (archived)
- No release notes were published for this version.

## 2.7 - 2019-03-12 (archived)
- No release notes were published for this version.

## 2.6 - 2019-01-09 (archived)
- No release notes were published for this version.

## 2.5 - 2018-09-28 (archived)
- No release notes were published for this version.

## 2.4 - 2018-09-25 (archived)
- No release notes were published for this version.

## 2.3 - 2017-10-23 (archived)
- No release notes were published for this version.

## 2.2 - 2017-10-23 (archived)
- No release notes were published for this version.

## 2.1 - 2017-10-12 (archived)
- No release notes were published for this version.

## 2.0 - 2017-09-13 (archived)
- No release notes were published for this version.
