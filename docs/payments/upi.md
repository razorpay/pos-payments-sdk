# UPI payment

## Purpose

`RazorpayAPI.upiTransaction()` takes a payment through UPI.

## When to use

Use it when your app already knows that the customer pays by UPI. If the customer should choose the mode, use [Pay](pay.md).

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.upiTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | Amount to collect. |
| `upi.payerVPA` | string | See note | The customer's UPI address (virtual payment address), for example `xyz@upi`. The `upi` object sits at the top level of the request, next to `amount`. |
| `options.references.reference1` ... `reference7` | string | No | References for the payment. `reference1` is the primary one: keep it unique. Up to 56 characters each. |
| `options.references.additionalReferences` | array of strings | No | Secondary context for the payment. |
| `options.customer.name`, `mobileNo`, `email` | string | No | Customer details, used for the e-receipt. |

Send `upi.payerVPA`; the examples on this page always include it.

> **Note.** Put the `upi` object at the top level of the request, as shown here, not inside `options`.

Minimal example:

```json
{
    "amount": "123",
    "upi": {
        "payerVPA": "xyz@upi"
    },
    "options": {
        "references": {
            "reference1": "1234",
            "additionalReferences": [
                "addRef_xx1",
                "addRef_xx2"
            ]
        },
        "customer": {
            "name": "xyz",
            "mobileNo": "1234567890",
            "email": "abc@xyz.com"
        }
    }
}
```

Building the request and calling the API:

```java
private static final int REQUEST_CODE_UPI = 10014;

private void doUPITxn() throws JSONException {
    JSONObject jsonRequest = new JSONObject();
    JSONObject jsonOptionalParams = new JSONObject();
    JSONObject jsonReferences = new JSONObject();
    JSONObject jsonCustomer = new JSONObject();
    JSONObject jsonUpi = new JSONObject();

    // Customer
    jsonCustomer.put("name", "name of the customer");
    jsonCustomer.put("mobileNo", "mobile number of the customer");
    jsonCustomer.put("email", "email of the customer");

    // References
    jsonReferences.put("reference1", "Reference 1");
    jsonReferences.put("reference2", "Reference 2");
    jsonReferences.put("reference3", "Reference 3");

    // Additional references
    JSONArray array = new JSONArray();
    array.put("addRef_xx1");
    array.put("addRef_xx2");
    jsonReferences.put("additionalReferences", array);

    // Optional params
    jsonOptionalParams.put("references", jsonReferences);
    jsonOptionalParams.put("customer", jsonCustomer);

    // UPI
    jsonUpi.put("payerVPA", "xyz@upi");

    // Final request
    jsonRequest.put("amount", 123);
    jsonRequest.put("upi", jsonUpi);
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.upiTransaction(this, REQUEST_CODE_UPI, jsonRequest);
}
```

## Response

Success:

```json
{
    "error": "",
    "status": "success",
    "result": {
        "txn": {
            "txnId": "181212071312855E020040180",
            "txnDate": "1544618593000",
            "amount": "123",
            "amountOriginal": "1",
            "amountCashBack": "",
            "amountAdditional": "",
            "currencyCode": "INR",
            "paymentMode": "UPI",
            "authCode": "2518640000",
            "deviceSerial": "",
            "mid": "",
            "tid": "",
            "emiId": "",
            "signReqd": "false",
            "status": "AUTHORIZED",
            "txnType": "CHARGE",
            "settlementStatus": "SETTLED",
            "postingDate": "1544618593000",
            "rrNumber": "1677340000",
            "invoiceNumber": "",
            "pgInvoiceNumber": "",
            "batchNumber": ""
        },
        "references": {
            "reference1": "1234",
            "additionalReferences": [
                "addRef_xx1",
                "addRef_xx2"
            ]
        },
        "customer": {
            "name": "xyz",
            "mobileNo": "1234567890",
            "email": "abc@xyz.com"
        },
        "receipt": {
            "receiptDate": "2018-12-12T12:43:13+0530",
            "receiptUrl": "https://<receipt-host>/r/o/<receipt-id>"
        },
        "cardDetails": "",
        "cheque": "",
        "upi": {
            "payerVPA": "xyz@upi"
        }
    }
}
```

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

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_UPI || data == null || !data.hasExtra("response")) {
        return;
    }
    try {
        JSONObject response = new JSONObject(data.getStringExtra("response"));
        if (resultCode == RESULT_OK) {
            JSONObject txn = response.getJSONObject("result").getJSONObject("txn");
            String txnId = txn.getString("txnId");      // keep it: void, receipt and details use it
            String status = txn.getString("status");    // "AUTHORIZED" when the payment succeeded
            // Complete the order here.
        } else {
            JSONObject error = response.getJSONObject("error");
            String code = error.getString("code");
            String message = error.getString("message");
            // Show the message to the user and decide what to do from the code.
        }
    } catch (JSONException e) {
        // The response was not valid JSON: treat the payment as unknown and check its status.
    }
}
```

## Notes

- `result.txn.status` is `AUTHORIZED` when the payment succeeded.
- The `amount` and `amountOriginal` values in the sample response differ because it was recorded from a test payment.
- If the response never arrives, use [Check for an incomplete payment](../operations/check-incomplete-payment.md) instead of collecting again.
