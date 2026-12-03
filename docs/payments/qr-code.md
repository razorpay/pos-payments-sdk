# QR code payment

## Purpose

`RazorpayAPI.qrCodeTransaction()` takes a payment by QR code.

## When to use

Use it when your app already knows that the customer pays by QR code. If the customer should choose the mode, use [Pay](pay.md).

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.qrCodeTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | Amount to collect. |
| `options.references.reference1` ... `reference7` | string | No | References for the payment. `reference1` is the primary one: keep it unique. Up to 56 characters each. |
| `options.references.additionalReferences` | array of strings | No | Secondary context for the payment. |
| `options.customer.name`, `mobileNo`, `email` | string | No | Customer details, used for the e-receipt. |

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
private static final int REQUEST_CODE_QR_CODE = 10017;

private void doQrCodePayTxn() throws JSONException {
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
    jsonOptionalParams.put("references", jsonReferences);
    jsonOptionalParams.put("customer", jsonCustomer);

    // Final request
    jsonRequest.put("amount", 123);
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.qrCodeTransaction(this, REQUEST_CODE_QR_CODE, jsonRequest);
}
```

## Response

Success. The block below shows the structure of the response; each quoted sentence stands for the fields of that object, so the block is a schematic and not valid JSON:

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
        "card": {
            "card details, if applicable"
        },
        "merchant": {
            "merchant details"
        },
        "customer": {
            "customer details"
        },
        "receipt": {
            "receipt information"
        }
    }
}
```

The `txn` object has the same fields as in the [Pay](pay.md) sample.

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
    if (requestCode != REQUEST_CODE_QR_CODE || data == null || !data.hasExtra("response")) {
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

- For QR code payments SDK 4.01 returns success only when the response carries a transaction id and the status `AUTHORIZED`. If not, you get `EZECLI_323037` ("Error occurred during payment. Call get transaction detail"). The payment may have been started: do not start a second one. Fetch the first one with [Fetch payment details](../operations/payment-details.md) using your `reference1`.
- If the response never arrives, use [Check for an incomplete payment](../operations/check-incomplete-payment.md).
