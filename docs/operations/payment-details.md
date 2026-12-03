# Fetch payment details

## Purpose

`RazorpayAPI.getTransaction()` retrieves the details of a payment by the reference you gave when you took it.

## When to use

After a payment, when you want to check its status, show the payment information, or recover from a payment whose response never arrived. For example, to check an order, look the payment up with the `reference1` value you sent.

## Request

```java
RazorpayAPI.getTransaction(Context context, int requestCode, JSONObject request);
```

> **Note.** The third argument is a `JSONObject`. SDK 4.01 has no form that takes a `String`: a call such as `getTransaction(this, code, "Reference number")` does not compile.

| Field | Type | Required | Description |
|---|---|---|---|
| `options.references.additionalReferences` | array of strings | Yes, to look a payment up | The reference number(s) to look up. These are the values you passed as `reference1` when you took the payment. |
| `doStopPayment` | boolean | No | Read by SDK 4.01. |
| `fetchAllTransaction` | boolean | No | Read by SDK 4.01. |

Example:

```json
{
    "options": {
        "references": {
            "additionalReferences": [
                "<YOUR_REFERENCE1>"
            ]
        }
    }
}
```

```java
private static final int REQUEST_CODE_GET_TXN = 10009;

private void getPaymentDetails(String reference1) throws JSONException {
    JSONObject references = new JSONObject();
    references.put("additionalReferences", new JSONArray().put(reference1));

    JSONObject options = new JSONObject();
    options.put("references", references);

    JSONObject request = new JSONObject();
    request.put("options", options);

    RazorpayAPI.getTransaction(this, REQUEST_CODE_GET_TXN, request);
}
```

## Response

The response contains an array of the payments that match. The `data` field is an array because the same reference number can have more than one payment. The structure is:

```text
{
    "status": "success",
    "error": "",
    "result": {
        "data": [
            {
                "txn": {
                    "transaction details"
                },
                "references": {
                    "External references, if available"
                },
                "cheque": {
                    "cheque details, if applicable"
                },
                "card": {
                    "card details, if applicable"
                },
                "merchant": {
                    "merchant details"
                },
                "customer": {
                    "customer details, if available"
                },
                "receipt": {
                    "receipt information"
                },
                "wallet": {
                    "wallet details, if applicable"
                }
            }
        ]
    }
}
```

The block is a schematic, not valid JSON: each quoted sentence stands for the fields of that object. The `txn` object has the same fields as in the [Pay](../payments/pay.md) sample.

Failure: the usual `fail` envelope. A general error in this call is `RZPCLI_323011` ("Error occurred in get Transaction Detail").

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_GET_TXN || data == null || !data.hasExtra("response")) {
        return;
    }
    try {
        JSONObject response = new JSONObject(data.getStringExtra("response"));
        if (resultCode == RESULT_OK) {
            JSONArray payments = response.getJSONObject("result").getJSONArray("data");
            for (int i = 0; i < payments.length(); i++) {
                JSONObject txn = payments.getJSONObject(i).getJSONObject("txn");
                String txnId = txn.getString("txnId");
                String status = txn.getString("status");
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

- Use a unique `reference1` for every payment so that the lookup returns the payment you mean. See [Pay](../payments/pay.md).
- SDK 4.01 reads the reference numbers from `options.references.additionalReferences`; the number to look up is the one you passed as `reference1`. If a lookup returns nothing, test it on the demo environment and ask Razorpay POS support.
- To search by user and date instead, use [Fetch payment history](payment-history.md).
