# Releases

The Razorpay POS SDK is distributed as an Android library (`.aar`). Download the file, add it to your project and follow the [quick start](../README.md#quick-start-native-android) and the [integration guide](https://slashdocs.razorpay.com/app/d/doc_rpkivdu4hrx4nbds).

The current version is **`4.01`**. It is the only version published here.

Binaries are published exactly as released by the SDK build. Verify the download against `SHA256SUMS`:

```bash
cd releases && shasum -a 256 -c SHA256SUMS
```

| Version | Status | Released | File | Size | SHA-256 |
|---|---|---|---|---|---|
| 4.01 | Current | 2026-12-03 | [`razorpay-pos-payments-sdk-4.01.aar`](4.01/razorpay-pos-payments-sdk-4.01.aar) | 130 KB | `76f31baf4ab6da5c...` |

## Notes

* From 4.01 the file is named `razorpay-pos-payments-sdk-<version>.aar`. Earlier versions were named `razorpay-pos-sdk-<version>.aar`; if you upgrade, update the file name in your Gradle dependency.
* The `.aar` file is an unchanged binary. From 4.01 the class to call is `com.eze.api.RazorpayAPI`. Package names inside the file (`com.eze.api`, `com.ezetap.sdk`) keep their original names.
* Release notes are in the [changelog](../CHANGELOG.md).
