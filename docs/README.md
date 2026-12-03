# Razorpay POS SDK documentation

Documentation for the **Razorpay POS SDK** for Android, version **3.13** (latest).

In short:

- The SDK is an Android library (`.aar`) that lets your app take payments on a Razorpay POS device.
- Your app calls `EzeAPI` methods with a JSON request and gets a JSON response in `onActivityResult`.
- The SDK passes each call to the **Razorpay POS Service App** on the device, which handles the card reader, the customer and the Razorpay POS servers.
- It supports card, UPI, QR code, wallet, cash, cheque and remote payments. One `pay` call can offer all the modes enabled for you.
- The same SDK works from Cordova, React Native and Flutter apps (Android only).

## Recommended reading order

1. [Getting started](getting-started.md): how the SDK works, installing the AAR, the calling convention, a first call.
2. [Initialize](initialize.md): the first call, and what DEMO and PROD really do.
3. [Pay](payments/pay.md), or the page for one payment mode.
4. [Handling failures](guides/handling-failures.md) and [Error codes](errors.md).
5. [After the payment](guides/post-payment.md): receipts, void, history.
6. [Testing](testing.md), then [Go live](go-live.md).

## Contents

### Start

| Page | What it covers |
|---|---|
| [Getting started](getting-started.md) | What the SDK is, how it works, install, the calling convention, a minimal example |
| [Initialize](initialize.md) | The initialize call, its fields, DEMO and PROD, `playStoreHosting` |
| [Testing](testing.md) | Testing end to end, and the amounts that simulate errors |
| [Go live](go-live.md) | Moving from the demo environment to production |

### Payments

| Page | SDK call |
|---|---|
| [Pay](payments/pay.md) | `pay`: any enabled payment mode |
| [Card](payments/card.md) | `cardTransaction` |
| [UPI](payments/upi.md) | `upiTransaction` |
| [QR code](payments/qr-code.md) | `qrCodeTransaction` |
| [Wallet](payments/wallet.md) | `walletTransaction` |
| [Cash](payments/cash.md) | `cashTransaction` |
| [Cheque](payments/cheque.md) | `chequeTransaction` |
| [Remote pay](payments/remote-pay.md) | `remotePayment` |

### Operations

| Page | SDK call |
|---|---|
| [Check for an incomplete payment](operations/check-incomplete-payment.md) | `checkForIncompleteTransaction` |
| [Void a payment](operations/void-payment.md) | `voidTransaction` |
| [Fetch payment details](operations/payment-details.md) | `getTransaction` |
| [Fetch payment history](operations/payment-history.md) | `searchTransaction` |
| [Send a receipt](operations/send-receipt.md) | `sendReceipt` |
| [Print a receipt](operations/print-receipt.md) | `printReceipt`, `printBitmap` |
| [Close the SDK](operations/close.md) | `close` |

### Guides

| Page | What it covers |
|---|---|
| [Handling failures](guides/handling-failures.md) | The kinds of failure and what to do |
| [After the payment](guides/post-payment.md) | What you can do once a payment is complete |
| [Service fee](guides/service-fee.md) | Charging a convenience fee to the consumer |
| [Meal cards](guides/meal-cards.md) | Accepting meal cards |
| [Multi-account](guides/multi-account.md) | Collecting payments into more than one account |
| [Payment notifications](guides/payment-notifications.md) | Server-to-server notification of payments |

### Reference

| Page | What it covers |
|---|---|
| [Error codes](errors.md) | Every error code, with its message |
| [API reference](api-reference.md) | All 46 public `EzeAPI` methods in SDK 3.13 |
| [Naming](naming.md) | Which SDK names keep their original form, and why |

### Other platforms

| Page | Platform |
|---|---|
| [Cordova](platforms/cordova.md) | Apache Cordova (Android) |
| [React Native](platforms/react-native.md) | React Native (Android) |
| [Flutter](platforms/flutter.md) | Flutter (Android) |

## Conventions

- Examples use placeholders such as `<YOUR_DEMO_APP_KEY>`. Never put real keys in source control.
- Every page that describes a call follows the same layout: Purpose, When to use, Request, Response, Handling the result, Notes.
- Java examples build the request with `JSONObject`, so the method that builds it must declare or catch `JSONException`.
- A response that is shown as a schematic (quoted sentences instead of fields) is marked as such.

## Getting help

Email **pos-integrations@razorpay.com**.

The repository [README](../README.md) has the quick start, and [`releases/`](../releases/README.md) has the SDK files for each version.
