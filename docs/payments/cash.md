# Cash payment

## Purpose

`RazorpayAPI.cashTransaction()` records a payment that the customer made in cash. Razorpay POS records the payment and returns a receipt.

## When to use

Use it when the customer pays in cash and you want the payment recorded together with your card, UPI and other payments. If the customer should choose the mode, use [Pay](pay.md).

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.cashTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | The cash amount received. |
| `options.references.reference1` ... `reference7` | string | No | References for the payment. `reference1` is the primary one: keep it unique. Up to 56 characters each. |
| `options.references.additionalReferences` | array of strings | No | Secondary context for the payment. |
| `options.customer.name`, `mobileNo`, `email` | string | No | Customer details, used for the e-receipt. |
| `options.amountCashback` | number | No | Cashback is not allowed in a cash transaction: send `0` or leave it out. |
| `options.amountTip` | number | No | Tip amount. |

Minimal example:

```json
{
    "amount": "123",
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
private static final int REQUEST_CODE_CASH = 10005;

private void doCashTxn() throws JSONException {
    JSONObject jsonRequest = new JSONObject();
    JSONObject jsonOptionalParams = new JSONObject();
    JSONObject jsonReferences = new JSONObject();
    JSONObject jsonCustomer = new JSONObject();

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
    jsonOptionalParams.put("amountCashback", "00.00");   // cannot have cashback in a cash transaction
    jsonOptionalParams.put("amountTip", "00.00");
    jsonOptionalParams.put("references", jsonReferences);
    jsonOptionalParams.put("customer", jsonCustomer);

    // Final request
    jsonRequest.put("amount", "123");
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.cashTransaction(this, REQUEST_CODE_CASH, jsonRequest);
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
            "txnId": "181212065513125E010066101",
            "txnDate": "1544617513000",
            "amount": "123",
            "amountOriginal": "123",
            "amountCashBack": "",
            "amountAdditional": "",
            "currencyCode": "INR",
            "paymentMode": "CASH",
            "authCode": "",
            "deviceSerial": "",
            "mid": "",
            "tid": "",
            "emiId": "",
            "signReqd": "false",
            "status": "AUTHORIZED",
            "txnType": "CHARGE",
            "settlementStatus": "SETTLED",
            "postingDate": "1544617513000",
            "rrNumber": "",
            "invoiceNumber": "",
            "pgInvoiceNumber": "",
            "batchNumber": ""
        },
        "customer": {
            "name": "xyz",
            "mobileNo": "1234567890",
            "email": "abc@xyz.com"
        },
        "receipt": {
            "receiptDate": "2018-12-12T12:25:13+0530",
            "receiptUrl": "https://<receipt-host>/r/o/<receipt-id>"
        },
        "references": {
            "reference1": "1234",
            "additionalReferences": [
                "addRef_xx1",
                "addRef_xx2"
            ]
        },
        "cheque": "",
        "cardDetails": "",
        "upi": ""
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
    if (requestCode != REQUEST_CODE_CASH || data == null || !data.hasExtra("response")) {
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

- Cash payment must be enabled for your merchant account. If it is not, the call fails with `EZETAP_0000168` (see [Error codes](../errors.md)).
- A cash payment is recorded as settled at once (`settlementStatus` is `SETTLED` in the sample).
