# Flutter

Use this page if your app is built with Flutter. The binding works on **Android only**: the SDK has no iOS version.

## How it works

1. Your app includes the SDK, through the Flutter package, and collects payments.
2. The SDK talks to the Razorpay POS Service App.
3. The Service App talks to the card device and the Razorpay POS servers to finish the payment and tells the SDK the status.

This is the same flow as for a native app: see [Getting started](../getting-started.md#how-it-works).

## The package: legacy name

The SDK is used through the package **`ezetap_sdk`** on pub.dev. In Dart you import `package:ezetap_sdk/ezetap_sdk.dart` and call the class `EzetapSdk`.

These are legacy names. They stay until a Razorpay-named package is published, because the app depends on the package that already exists. The package bundles the native SDK, so the SDK version you get is decided by the version of the package you choose, not by this repository. It may be older than the latest SDK in [`releases/`](../../releases/README.md): check the package's own changelog on pub.dev. See [Naming](../naming.md).

A working app is in [`samples/flutter`](../../samples/flutter/).

## Prerequisites

- Flutter 3.x and the Android SDK.
- An Android device (a Razorpay POS terminal, or a phone with the Razorpay POS Service App). The SDK supports Android 5.0 (API 21) and higher.
- An app key from Razorpay POS: see [Getting started](../getting-started.md#get-demo-access).

## Install

Add the package to `pubspec.yaml`:

```yaml
dependencies:
  ezetap_sdk: ^0.1.1
```

The sample in this repository pins `^0.1.0`. Use the newest version that pub.dev offers and check it with the sample. Then run `flutter pub get`, and import:

```dart
import 'package:ezetap_sdk/ezetap_sdk.dart';
```

## Use

The sample passes each request as a **JSON string** (`jsonEncode`) and gets the response as a string. Do the same.

```dart
import 'dart:convert';

final request = {
  'appMode': 'DEMO',
  'demoAppKey': '<YOUR_DEMO_APP_KEY>',
  'prodAppKey': '<YOUR_PROD_APP_KEY>',
  'merchantName': '<MERCHANT_NAME>',
  'userName': '<USER_ID>',
  'currencyCode': 'INR',
  'captureSignature': 'false',
  'prepareDevice': 'false',
};

final String? result = await EzetapSdk.initialize(jsonEncode(request));
final response = jsonDecode(result ?? '{}');   // { status: 'success' | 'fail', result, error }
```

Taking a payment:

```dart
Future<void> onPaymentClicked() async {
  final request = {
    'amount': '100',
    'options': {
      'references': {'reference1': '<UNIQUE_ORDER_ID>'},
    },
  };
  final String? result = await EzetapSdk.pay(jsonEncode(request));
  if (!mounted) return;
  setState(() {
    _result = result;
  });
}
```

The request and response fields are the ones on the pages of this documentation: [Initialize](../initialize.md), [Pay](../payments/pay.md) and so on.

## Calls

The sample calls these methods of the `EzetapSdk` class:

| Method | Argument |
|---|---|
| `initialize`, `sendReceipt`, `serviceRequest`, `searchTransaction`, `getTransaction`, `attachSignature`, `pay`, `cardTransaction`, `cashTransaction`, `walletTransaction`, `chequeTransaction`, `upiTransaction`, `qrCodeTransaction`, `remotePayment`, `brandEMITransaction`, `normalEMITransaction`, `preAuth`, `confirmPreAuth`, `releasePreAuth`, `stopPayment`, `refundTransaction` | request, as a JSON string |
| `voidTransaction`, `printReceipt` | transaction id string |
| `printBitmap` | Base64 image string |
| `checkForIncompleteTransaction` | request (an empty request works) |
| `prepareDevice`, `scanBarcode`, `getCardInfo`, `checkForUpdates`, `logout` | none |

`logout` is the Flutter name of the SDK's [`close`](../operations/close.md).

The Dart source of the package is not part of this repository, so these names have not been checked against the package.

## Notes

- Check `status` in the JSON response: a failed operation does not throw. The sample also treats a platform exception as a failure.
- The sample asks for the *install unknown apps* and *storage* permissions at start. Newer SDK builds no longer download the Service App, so these may not be needed. Check with the package version you use.
