# Handling payment failures

## Purpose

This guide explains the kinds of failure you can get from a call, and what your app should do for each.

## When to use

Read it before you ship. Every call can fail, and a payment call can also end in an unknown state.

## The three kinds of failure

| Kind | Code prefix | Cause | Who deals with it |
|---|---|---|---|
| Input validation (SDK) failures | `EZECLI_` | Your request is wrong, or the SDK is not installed or set up correctly | You, at development time |
| Razorpay POS server failures | `EZETAP_` | The account is not set up for the call, or the payment gateway, bank or wallet refused or did not answer | The user, who must be told |
| Anomalies | `EZECLI_323009` (and `EZECLI_323037`) | The payment was started, but the app did not get a clear result | Your app, by checking the payment status |

All failures arrive as `resultCode == RESULT_CANCELED` with `status` set to `fail` and an `error` object that has a `code` and a `message`. See [Getting started](../getting-started.md#the-result). All codes are listed in [Error codes](../errors.md).

## 1. Input validation failures

The SDK checks your request and its own setup before it calls the Service App. Example response:

```json
{
    "status": "fail",
    "error": {
        "code": "EZECLI_323007",
        "message": "Mandatory parameters are missing"
    }
}
```

All SDK failures should be handled at development time, so that they cannot reach the field. Most come from an improper SDK installation or setup, or from wrong input. They also happen if you call an API that you are not authorised to call.

The input-validation failures are:

| Error code | Error message |
|---|---|
| `EZECLI_323001` | Something went wrong while calling Marshmallow permission API. Please make sure you add Google support library to your project. |
| `EZECLI_323002` | Failed to install the service app, Please try again later |
| `EZECLI_323003` | Service app installation was cancelled |
| `EZECLI_323004` | Service app installation failed |
| `EZECLI_323005` | Service app installation was aborted |
| `EZECLI_323006` | Device not initialized, call INITIALIZE API |
| `EZECLI_323007` | Mandatory parameters are missing |
| `EZECLI_323016` | Please fill the amount |
| `EZECLI_323020` | User denied permission to access storage. Service App could not be downloaded |
| `EZECLI_323021` | Storage permission denied by user. Goto Settings -> Apps -> Select your application -> Permissions -> Enable Storage. |
| `EZECLI_323026` | Please fill the mobile number |
| `EZECLI_323027` | Please fill the transaction id |
| `ERROR_323024` | Email is invalid |

> **Note.** SDK 3.13 uses the codes shown above (the same codes as in SDK 2.25 and later). `EZECLI_323041` means "Not able to find the valid action to continue." Branch on the codes in this table.

## 2. Server failures

These happen when your account is configured wrongly for the call, when the payment gateway, bank or wallet returns an error, or when the server cannot reach them. The code starts with `EZETAP_`. Example:

```json
{
    "status": "fail",
    "error": {
        "code": "EZETAP_1000008",
        "message": "Expired Card / Invalid Expiration Date. Please use a valid card."
    }
}
```

The message says what went wrong and what the user can do. Show it to the user in a dialog or a toast so that they can act on it. The full list is in [Error codes](../errors.md).

## 3. Anomalies

An anomaly is a failure after which you cannot tell whether the payment happened. The documented anomaly code is:

| Error code | Error message |
|---|---|
| `EZECLI_323009` | Error occurred during TAKE PAYMENT |

SDK 3.13 adds `EZECLI_323037` ("Error occurred during payment. Call get transaction detail"), which has the same meaning.

For an anomaly, **do not simply charge again**. Follow these steps:

1. Keep the `reference1` of the payment.
2. Fetch the payment: [Fetch payment details](../operations/payment-details.md) with that `reference1`.
3. If a payment exists and `result.txn.status` is `AUTHORIZED`, treat the order as paid.
4. If a payment exists with another status, or none exists, you can let the user try again.
5. Also call [Check for an incomplete payment](../operations/check-incomplete-payment.md) when your app starts, so that a payment that was interrupted by a crash or a closed app is recovered.

## Notes

- Use the `code`, not the `message`, to decide what to do. Messages can change.
- Store the `txnId` of every successful payment: you need it to [void](../operations/void-payment.md) it and to send or print receipts.
- To provoke failures on purpose on the demo environment, see [Testing](../testing.md).
