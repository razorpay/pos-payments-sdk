# API reference

All public methods of the `RazorpayAPI` class in SDK **4.01**, taken from the compiled library. There are 52. They are all `public static void` methods of `com.eze.api.RazorpayAPI`, and all take a `Context` (which must be an `Activity`) and an `int` request code first. The result of every call arrives in `onActivityResult`: see [Getting started](getting-started.md#the-calling-convention).

The signatures are exactly as the compiled library declares them. They show the types only: the library does not carry parameter names. The third argument is the request: a `JSONObject` for most calls, a `String` (a transaction id) for `voidTransaction` and `printReceipt`, and absent for calls that need no input.

A method with "-" in the Guide column exists in the library, but this documentation has no page for it. Its one-line purpose below is taken from its name, the changelog or its error messages. Do not rely on such a method without checking with Razorpay POS support: its request fields are not documented here.

| Method | Signature | Purpose | Guide |
|---|---|---|---|
| `initialize` | `public static void initialize(android.content.Context, int, org.json.JSONObject)` | Prepare the SDK for payments and select environment and account. | [Initialize](initialize.md) |
| `deviceLogin` | `public static void deviceLogin(android.content.Context, int, org.json.JSONObject)` | Initialize using a device serial number instead of an app key (added in 3.9). | - |
| `prepareDevice` | `public static void prepareDevice(android.content.Context, int)` | Prepare the card reader with the latest encryption keys. (The `prepareDevice` field of `initialize` does this at start-up.) | - |
| `getCardInfo` | `public static void getCardInfo(android.content.Context, int, org.json.JSONObject)` | Read card information (added in 3.6). | - |
| `getLoyaltyCardInfo` | `public static void getLoyaltyCardInfo(android.content.Context, int, org.json.JSONObject)` | Read loyalty card information. | - |
| `sendReceipt` | `public static void sendReceipt(android.content.Context, int, org.json.JSONObject)` | Send the e-receipt of a payment by SMS or e-mail. | [Send a receipt](operations/send-receipt.md) |
| `walletTransaction` | `public static void walletTransaction(android.content.Context, int, org.json.JSONObject)` | Take a wallet payment. | [Wallet payment](payments/wallet.md) |
| `chequeTransaction` | `public static void chequeTransaction(android.content.Context, int, org.json.JSONObject)` | Record a cheque payment. | [Cheque payment](payments/cheque.md) |
| `serviceRequest` | `public static void serviceRequest(android.content.Context, int, org.json.JSONObject)` | Raise a service request (issue type, description, tags, merchant contact). | - |
| `cardTransaction` | `public static void cardTransaction(android.content.Context, int, org.json.JSONObject)` | Take a card payment: sale, sale with cashback, or cash at POS. | [Card payment](payments/card.md) |
| `cashTransaction` | `public static void cashTransaction(android.content.Context, int, org.json.JSONObject)` | Record a cash payment. | [Cash payment](payments/cash.md) |
| `remotePayment` | `public static void remotePayment(android.content.Context, int, org.json.JSONObject)` | Start a remote payment: the customer pays through a link sent by SMS. | [Remote payment](payments/remote-pay.md) |
| `displayTransactionHistory` | `public static void displayTransactionHistory(android.content.Context, int, org.json.JSONObject)` | Show the list of payments in the POS App. | - |
| `searchTransaction` | `public static void searchTransaction(android.content.Context, int, org.json.JSONObject)` | List payments for a user and dates. | [Fetch payment history](operations/payment-history.md) |
| `getTransaction` | `public static void getTransaction(android.content.Context, int, org.json.JSONObject)` | Fetch the details of a payment by reference. | [Fetch payment details](operations/payment-details.md) |
| `checkForIncompleteTransaction` | `public static void checkForIncompleteTransaction(android.content.Context, int)` | Check for a payment that was started but not completed. | [Check for an incomplete payment](operations/check-incomplete-payment.md) |
| `checkForIncompleteTransaction` | `public static void checkForIncompleteTransaction(android.content.Context, int, org.json.JSONObject)` | Check for a payment that was started but not completed. | [Check for an incomplete payment](operations/check-incomplete-payment.md) |
| `voidTransaction` | `public static void voidTransaction(android.content.Context, int, java.lang.String)` | Cancel a payment before settlement. | [Void a payment](operations/void-payment.md) |
| `attachSignature` | `public static void attachSignature(android.content.Context, int, org.json.JSONObject)` | Attach a captured signature to a payment. | - |
| `upiTransaction` | `public static void upiTransaction(android.content.Context, int, org.json.JSONObject)` | Take a UPI payment. | [UPI payment](payments/upi.md) |
| `pay` | `public static void pay(android.content.Context, int, org.json.JSONObject)` | Universal pay: take a payment in any enabled mode. | [Pay](payments/pay.md) |
| `showAllEmiByRazorPay` | `public static void showAllEmiByRazorPay(android.content.Context, int, org.json.JSONObject)` | Show the EMI options offered by Razorpay. | - |
| `qrCodeTransaction` | `public static void qrCodeTransaction(android.content.Context, int, org.json.JSONObject)` | Take a QR code payment. | [QR code payment](payments/qr-code.md) |
| `brandEMITransaction` | `public static void brandEMITransaction(android.content.Context, int, org.json.JSONObject)` | Take a brand EMI payment. | - |
| `normalEMITransaction` | `public static void normalEMITransaction(android.content.Context, int, org.json.JSONObject)` | Take a normal EMI payment. | - |
| `printReceipt` | `public static void printReceipt(android.content.Context, int, java.lang.String)` | Print the receipt of a payment on a device with a printer. | [Print a receipt](operations/print-receipt.md) |
| `printBitmap` | `public static void printBitmap(android.content.Context, int, org.json.JSONObject)` | Print a bitmap image that you supply. | [Print a receipt (custom receipt)](operations/print-receipt.md#print-a-custom-receipt) |
| `scanBarcode` | `public static void scanBarcode(android.content.Context, int, org.json.JSONObject)` | Scan a barcode. | - |
| `loadBalance` | `public static void loadBalance(android.content.Context, int, org.json.JSONObject)` | Load a balance. | - |
| `updateBalance` | `public static void updateBalance(android.content.Context, int, org.json.JSONObject)` | Update a balance. | - |
| `requestBalance` | `public static void requestBalance(android.content.Context, int, org.json.JSONObject)` | Request a balance. | - |
| `close` | `public static void close(android.content.Context, int)` | End the SDK session. | [Close the SDK](operations/close.md) |
| `resetPWD` | `public static void resetPWD(android.content.Context, int, org.json.JSONObject)` | Reset a password. | - |
| `preAuth` | `public static void preAuth(android.content.Context, int, org.json.JSONObject)` | Start a pre-authorisation. | - |
| `confirmPreAuth` | `public static void confirmPreAuth(android.content.Context, int, org.json.JSONObject)` | Confirm a pre-authorisation. | - |
| `releasePreAuth` | `public static void releasePreAuth(android.content.Context, int, org.json.JSONObject)` | Release a pre-authorisation. | - |
| `stopPayment` | `public static void stopPayment(android.content.Context, int, org.json.JSONObject)` | Stop the listed payments. | - |
| `updateSetting` | `public static void updateSetting(android.content.Context, int, org.json.JSONObject)` | Update a user setting. | - |
| `getLoginResponse` | `public static void getLoginResponse(android.content.Context, int)` | Get the login response of the current session. | - |
| `getDeviceInfo` | `public static void getDeviceInfo(android.content.Context, int, org.json.JSONObject)` | Get information about the device. | - |
| `getSoundBoxDeviceInfo` | `public static void getSoundBoxDeviceInfo(android.content.Context, int, org.json.JSONObject)` | Get information about a soundbox device. | - |
| `refundTransaction` | `public static void refundTransaction(android.content.Context, int, org.json.JSONObject)` | Refund a payment. | - |
| `subscribeToTopics` | `public static void subscribeToTopics(android.content.Context, int, org.json.JSONObject)` | Subscribe to notification topics. | - |
| `unSubscribeToTopics` | `public static void unSubscribeToTopics(android.content.Context, int, org.json.JSONObject)` | Unsubscribe from notification topics. | - |
| `acknowledgeToNotification` | `public static void acknowledgeToNotification(android.content.Context, int, org.json.JSONObject)` | Acknowledge a notification. | - |
| `dqrDeviceLinkage` | `public static void dqrDeviceLinkage(android.content.Context, int, org.json.JSONObject)` | Link a device serial number to a DQR device. | - |
| `printPendingSQRChargeSlips` | `public static void printPendingSQRChargeSlips(android.content.Context, int)` | Print pending charge slips of static QR payments. | - |
| `dqrTransaction` | `public static void dqrTransaction(android.content.Context, int, org.json.JSONObject)` | Take a payment on a DQR device. | - |
| `updateSession` | `public static void updateSession(android.content.Context, int, org.json.JSONObject)` | Update the session of the POS App (session cookie and last update time). | - |
| `initializeSDK` | `public static void initializeSDK(android.content.Context, int, org.json.JSONObject)` | Start the POS App's service. | - |
| `invokeBatteryOptimizations` | `public static void invokeBatteryOptimizations(android.content.Context, int, org.json.JSONObject)` | Check or change the battery optimisation settings for the POS App. | - |
| `checkPrinterStatus` | `public static void checkPrinterStatus(android.content.Context, int)` | Check the status of the device's printer. | - |

## Notes

- `checkForIncompleteTransaction` has two forms: with and without a `JSONObject`. SDK 4.01 ignores the object.
- `getTransaction` takes a `JSONObject` in SDK 4.01. There is no `String` form.
- The class also has a public no-argument constructor. Do not use it: all methods are static.
- `com.eze.api.EzeAPI` has the same 52 methods with the same signatures. It is deprecated and forwards every call to `RazorpayAPI`, so code written for earlier versions keeps working. Use `RazorpayAPI` in new code: see [Naming](naming.md).
- `checkForUpdates` and `installApk` were removed in 4.01: the SDK no longer downloads or installs the POS App. See the [changelog](../CHANGELOG.md).
