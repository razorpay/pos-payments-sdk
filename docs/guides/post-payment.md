# After the payment

## Purpose

This page lists what you can do once a payment is complete.

## When to use

After a call to [Pay](../payments/pay.md) or to any of the mode-specific payment calls has returned a successful result. Most of these calls need the `txnId` from `result.txn.txnId`, so store it.

## What you can do

| I want to... | Page | SDK call |
|---|---|---|
| Send the receipt to the customer by SMS or e-mail | [Send a receipt](../operations/send-receipt.md) | `sendReceipt` |
| Print the receipt on a device with a printer | [Print a receipt](../operations/print-receipt.md) | `printReceipt`, `printBitmap` |
| Cancel the payment, on the same day | [Void a payment](../operations/void-payment.md) | `voidTransaction` |
| Get notified on my server when a payment completes | [Payment notifications](payment-notifications.md) | none: configured with Razorpay POS support |
| Look up one payment | [Fetch payment details](../operations/payment-details.md) | `getTransaction` |
| List payments for a user and dates | [Fetch payment history](../operations/payment-history.md) | `searchTransaction` |

## Notes

- All of these calls use the same calling convention as the payment calls: see [Getting started](../getting-started.md#the-calling-convention).
- If a payment ended in an unknown state, read [Handling failures](handling-failures.md) first.
