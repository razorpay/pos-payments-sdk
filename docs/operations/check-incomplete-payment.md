# Check for an incomplete payment

## Purpose

`RazorpayAPI.checkForIncompleteTransaction()` checks whether the user has a payment that was started but never completed. If it finds one, the Razorpay POS App tells the user about it. If the payment succeeded, the call returns all its details.

## When to use

A response can go missing, so a payment can be left in an unknown state. Typical causes:

- a time-out on the device: no response arrived, and you do not know whether the payment succeeded,
- a network outage on the device: the request went through but the response did not come back,
- any other condition that stops the device from receiving the response from the server,
- your app crashed or was closed, or the POS App was,
- the user pressed the back button while the payment may already have reached Razorpay POS.

In these cases the POS App tells the user that an incomplete transaction was detected (the message "Response Not Received") and offers **Retrieve Transaction**. If the payment succeeded, the user completes it as usual, and gets the customer's signature if one is needed. If it failed, the user is told and can retry.

Razorpay POS strongly recommends that you call this API. The SDK also checks for incomplete payments on its own, but only when an SDK API is invoked. So, especially if you mostly take card payments, call it at suitable points in your app flow, for example:

- when the user logs in to your app,
- when your app starts,
- when cash is handled outside Razorpay POS and the user picks cash as the payment option.

## Request

```java
RazorpayAPI.checkForIncompleteTransaction(Context context, int requestCode);
RazorpayAPI.checkForIncompleteTransaction(Context context, int requestCode, JSONObject request);
```

The call has no request fields. Use the first form. The second form takes a `JSONObject`; SDK 4.01 ignores its content (and accepts `null`).

```java
private static final int REQUEST_CODE_CHECK_INCOMPLETE = 10010;

private void checkIncomplete() {
    RazorpayAPI.checkForIncompleteTransaction(this, REQUEST_CODE_CHECK_INCOMPLETE);
}
```

## Response

Success, when an incomplete payment was found. The structure of the response depends on the payment mode of that payment:

```text
{
    "status": "success",
    "error": "",
    "result": {
        "txn": {
            "transaction details"
        },
        "references": {
            "External references, if available"
        },
        "cheque": {
            "cheque details, if applicable"
        },
        "merchant": {
            "merchant details"
        },
        "customer": {
            "customer details"
        },
        "receipt": {
            "receipt information"
        },
        "wallet": {
            "wallet details, if applicable"
        },
        "upi": {
            "upi details, if applicable"
        },
        "cardDetails": {
            "card details, if applicable"
        }
    }
}
```

The block above is a schematic, not valid JSON: each quoted sentence stands for the fields of that object.

For example, if the pending payment was a card payment:

```json
{
    "status": "success",
    "error": "",
    "result": {
        "txn": {
            "txnId": "191129122530059E010070399",
            "cardLastFourDigit": "9533",
            "cardTxnTypeDesc": "EMV with PIN",
            "voidable": "true",
            "txnDate": "1575050130000",
            "amount": "390",
            "amountOriginal": "390",
            "amountCashBack": "0",
            "amountAdditional": "0",
            "currencyCode": "INR",
            "paymentMode": "CARD",
            "authCode": "D30438",
            "deviceSerial": "XXXXXXXX",
            "mid": "XXXXXXXXXXXXXXX",
            "tid": "XXXXXXXX",
            "emiId": "",
            "signReqd": "true",
            "status": "AUTHORIZED",
            "txnType": "CHARGE",
            "emiDetails": "",
            "issuerCode": "ICICI",
            "emiInterestRate": "",
            "emiStatus": "",
            "emiTerm": "",
            "totalPayBack": "",
            "totalCashBack": "",
            "serviceFeeAmount": "0",
            "settlementStatus": "PENDING",
            "postingDate": "1575050130000",
            "rrNumber": "RRC460F65FBAD3",
            "invoiceNumber": "30",
            "pgInvoiceNumber": "30",
            "batchNumber": "9"
        },
        "references": {
            "reference1": "aaaaa",
            "reference2": "bbbbb",
            "reference3": "ccccc",
            "additionalReferences": [
                "addRef_xx1",
                "addRef_xx2"
            ]
        },
        "cardDetails": {
            "maskedCardNo": "4539-60XX-XXXX-9533",
            "cardBrand": "VISA",
            "cardType": "CREDIT",
            "cardIssuer": "ICICI"
        },
        "merchant": {
            "merchantName": "XYZ Corporation",
            "merchantCode": "XYZ_CORP"
        },
        "customer": {
            "name": "xyz",
            "mobileNo": "1234567890",
            "email": "abc@xyz.com"
        },
        "receipt": {
            "receiptDate": "2019-11-29T17:55:30+0530",
            "receiptUrl": "https://<receipt-host>/r/o/<receipt-id>/"
        }
    }
}
```

When there is no pending payment, the call still succeeds. SDK 4.01 then returns a `message` instead of a transaction (for example `Incomplete txn check completed successfully. No pending transaction available.`). Look for `result.txn` before you use it.

Failure:

```json
{
    "status": "fail",
    "error": {
        "code": "EZETAP_1000008",
        "message": "Expired Card / Invalid Expiration Date. Please use a valid card."
    }
}
```

If the check itself fails you get `EZECLI_323017` ("Error occurred while checking for incomplete transactions").

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_CHECK_INCOMPLETE || data == null || !data.hasExtra("response")) {
        return;
    }
    try {
        JSONObject response = new JSONObject(data.getStringExtra("response"));
        if (resultCode == RESULT_OK) {
            JSONObject result = response.getJSONObject("result");
            if (result.has("txn")) {
                String txnId = result.getJSONObject("txn").getString("txnId");
                String status = result.getJSONObject("txn").getString("status");
                // A payment was recovered: update your order from txnId and status.
            } else {
                // Nothing was pending.
            }
        } else {
            JSONObject error = response.getJSONObject("error");
            String code = error.getString("code");
            String message = error.getString("message");
        }
    } catch (JSONException e) {
        // The response was not valid JSON.
    }
}
```

## Notes

- A recovered payment may still be unsigned. If `result.txn.signReqd` is `"true"`, the POS App takes the signature as part of the flow.
- See [Handling failures](../guides/handling-failures.md) for the full decision flow after an error, and [Fetch payment details](payment-details.md) to look up a single payment by your reference.
