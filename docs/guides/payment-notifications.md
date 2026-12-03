# Payment notifications

## Purpose

Razorpay POS can notify your server when a payment completes, whether it succeeded (`SUCCESS`) or failed (`FAILURE`). The notification is a `POST` request to a web service of yours, a callback.

This is a server-to-server feature. It is not part of the SDK, and no SDK call is involved.

## When to use

When your back end needs to know about every payment as soon as it happens, for example to reconcile orders even if the app never received the response. The notification is sent even when a payment fails.

## Set it up

1. **Build a callback URL.** A RESTful web service that accepts an HTTP `POST` request with a JSON body.
2. **Ask for notifications to be enabled.** Razorpay POS support switches on the notification API in your merchant configuration. Contact **pos-integrations@razorpay.com**.
3. **Allow the Razorpay POS addresses.** Razorpay POS servers run in a PCI DSS secure data center, so every address they use to talk to the outside must be documented and authorised. Allow the IP addresses of the Razorpay POS `PROD` and `DEMO` servers so that you can receive notifications. Also give Razorpay POS the IP address of your callback URL, so that the connection can be opened. Ask support for the current addresses.
4. **Match this specification:**
   1. URL: any URL of yours (a REST API).
   2. HTTP method: `POST`.
   3. Content-Type: `application/json`.
   4. Request body: JSON key-value pairs, as in the sample below.

The notification contains payment data. Restrict who can call your callback URL, and ask support whether HTTPS callback URLs are supported.

## Retries

Razorpay POS sends a `POST` to your endpoint and waits for an HTTP success response (status `200`). If your system is down or does not answer (a network problem, a time-out), Razorpay POS tries to notify you three times, 10 minutes apart. After the third failed attempt the notification is marked `FAILED` and no further attempt is made for that payment.

Sometimes your system receives the notification but fails to answer. Razorpay POS then keeps retrying, up to three times. **Your system must therefore handle, and ignore, duplicate notifications for the same payment.** Use `txnId` to detect duplicates.

## The notification body

The body is JSON. Its content depends on the payment mode, but most fields are the same. Some fields are filled only for some modes: cheque fields (bank details and so on) only for cheque payments, card fields only for card payments.

Your system must **ignore any attribute that is not documented**. Do not expect an undocumented field to be present in future. This keeps your application working when Razorpay POS adds or removes undocumented fields.

Sample (a card payment):

```json
{
  "amount": 2.0,
  "amountAdditional": 0.0,
  "amountCashBack": 0.0,
  "amountOriginal": 2.0,
  "authCode": "D40533",
  "batchNumber": "1",
  "currencyCode": "INR",
  "customerName": "John Doe",
  "customerReceiptUrl": "https://<receipt-host>/r/o/<receipt-id>",
  "deviceSerial": "XXXXXXXXXXXX",
  "externalRefNumber": "customer specific reference 1",
  "externalRefNumber2": "customer specific reference 2",
  "externalRefNumber3": "customer specific reference 3",
  "formattedPan": "4386-28XX-XXXX-4009",
  "invoiceNumber": "2",
  "mid": "FG-DUMMY-MID",
  "payerName": "John Doe",
  "paymentCardBrand": "VISA",
  "paymentCardType": "CREDIT",
  "paymentMode": "CARD",
  "pgInvoiceNumber": "2",
  "postingDate": 1423861938000,
  "rrNumber": "RR40533",
  "settlementStatus": "PENDING",
  "stan": "2",
  "status": "AUTHORIZED",
  "tid": "TERM-0",
  "txnId": "150214024218252E010000028",
  "txnType": "CHARGE",
  "userAgreement": "I agree to pay as per ... and receive chargeslip ...",
  "username": "<USER_NAME>"
}
```

## Notes

- `externalRefNumber`, `externalRefNumber2` and `externalRefNumber3` carry the references you sent with the payment (`reference1`, `reference2`, `reference3`).
- Answer with status `200` as soon as you have stored the notification, and do the slow work afterwards, so that Razorpay POS does not retry.
