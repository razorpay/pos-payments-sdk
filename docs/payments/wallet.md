# Wallet payment

## Purpose

`RazorpayAPI.walletTransaction()` takes a payment from a customer's wallet.

## When to use

Use it when your app already knows that the customer pays from a wallet. If the customer should choose the mode, use [Pay](pay.md).

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.walletTransaction(Context context, int requestCode, JSONObject request);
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
private static final int REQUEST_CODE_WALLET = 10012;

private void doWalletTxn() throws JSONException {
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
    jsonRequest.put("amount", "123");
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.walletTransaction(this, REQUEST_CODE_WALLET, jsonRequest);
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
            "transaction object"
        },
        "customer": {
            "customer object"
        },
        "receipt": {
            "receipt object"
        },
        "merchant": {
            "merchant information"
        },
        "wallet": {
            "wallet details"
        },
        "references": {
            "reference details, if available"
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
    if (requestCode != REQUEST_CODE_WALLET || data == null || !data.hasExtra("response")) {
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

- If the response never arrives, use [Check for an incomplete payment](../operations/check-incomplete-payment.md).
- The `wallet` object of the response holds the wallet details.
