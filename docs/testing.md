# Testing the integration

## Purpose

Test every payment feature end to end before you go to production, including failure cases and payment gateway errors.

## When to use

During development and before [Go live](go-live.md), on the demo environment with your demo app key and your demo device.

## Simulating errors

To let you test failures, the demo environment simulates an error for certain amounts. Send a payment for one of the amounts below and the payment fails with the error in the second column.

**Best practice:** Razorpay POS recommends testing at least 50% of these scenarios before you conclude your acceptance testing.

| Amount to be passed | Error |
|---|---|
| 408 | Transaction declined. Remove card |
| 410 | Processing failed. Payment gateway took too long to respond |
| 501 | Call Issuer |
| 504 | Pick Up |
| 505 | Do Not Honor |
| 508 | Honor with Id |
| 512 | Invalid Txn |
| 513 | Invalid Amount |
| 514 | Invalid Card No |
| 515 | No Such Issuer |
| 519 | Try After 1 Min |
| 522 | Suspected Malfunction |
| 523 | Transaction Fee Error |
| 526 | Duplicate Record |
| 531 | Declined |
| 533 | Expired Card |
| 534 | Suspected Card |
| 535 | Contact Acquirer |
| 536 | Restricted Card |
| 539 | No Credit Account |
| 542 | Time Out |
| 556 | No Card Record |
| 561 | Above Amt Limit |
| 585 | Batch Not Found |
| 590 | Cutoff in Process |
| 591 | Host Unavailable |
| 592 | Payment Failed, All terminal are busy |
| 596 | Err - Invalid Msg |
| 598 | Key Exchange Required (only for the V3 device) |
| 599 | Prepare device is required |
| 666 | Payment Gateway takes 1.5 minutes to respond |

Your app receives each failure as an `error` object with a `code` and a `message`: see [Error codes](errors.md) and [Handling failures](guides/handling-failures.md).

## A test plan

1. [Initialize](initialize.md) with `appMode` `DEMO` and your demo app key.
2. Take a successful payment in each mode that you will use, and check `result.txn.status` is `AUTHORIZED`.
3. Take payments for the amounts above and check that your app shows the error and lets the user continue.
4. Close your app while a payment is running, restart it, and check that [Check for an incomplete payment](operations/check-incomplete-payment.md) recovers it.
5. [Void](operations/void-payment.md) a payment, and [send](operations/send-receipt.md) and [print](operations/print-receipt.md) a receipt.
6. Fetch a payment by its reference: [payment details](operations/payment-details.md).

## Notes

- The amounts apply to the demo environment only.
- Use the demo device and the demo app key. Do not test on a device that is set up for production: a payment there is a real payment. See [Initialize](initialize.md#demo-and-prod).
- When you are done, follow [Go live](go-live.md).
