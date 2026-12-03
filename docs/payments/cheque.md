# Cheque payment

## Purpose

`RazorpayAPI.chequeTransaction()` captures the cheque details of a payment made by cheque and records the payment.

## When to use

Use it when the customer pays by cheque. If the customer should choose the mode, use [Pay](pay.md).

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.chequeTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | The cheque amount. |
| `cheque.chequeNumber` | string | Yes | The cheque number. |
| `cheque.bankCode` | string | Yes | The bank code, for example an IFSC code. |
| `cheque.chequeDate` | string | Yes | The cheque date, in the format `YYYY-MM-DD`. |
| `cheque.bankName` | string | No | The name of the bank. |
| `cheque.bankAccountNo` | string | No | The bank account number. |
| `options.references.reference1` ... `reference7` | string | No | References for the payment. `reference1` is the primary one: keep it unique. Up to 56 characters each. |
| `options.references.additionalReferences` | array of strings | No | Secondary context for the payment. |
| `options.customer.name`, `mobileNo`, `email` | string | No | Customer details, used for the e-receipt. |

The `cheque` object sits at the top level of the request, next to `amount` and `options`. The server requires the bank code, cheque number and cheque date: without them the call fails with `EZETAP_0000170`. A wrong date format fails with `EZETAP_0000171`.

> **Note.** Put the `cheque` object at the top level of the request, as shown here, not inside `options`. SDK 4.01 does not read a top-level `userName` for cheque payments, so the examples leave it out.

Minimal example:

```json
{
    "amount": "123",
    "cheque": {
        "chequeNumber": "123456",
        "bankCode": "icic0000234",
        "bankName": "xyz bank",
        "bankAccountNo": "1234567890",
        "chequeDate": "2019-01-01"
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
private static final int REQUEST_CODE_CHEQUE = 10013;

private void doChequeTxn() throws JSONException {
    JSONObject jsonRequest = new JSONObject();
    JSONObject jsonOptionalParams = new JSONObject();
    JSONObject jsonReferences = new JSONObject();
    JSONObject jsonCheque = new JSONObject();
    JSONObject jsonCustomer = new JSONObject();

    // Customer
    jsonCustomer.put("name", "name of customer");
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

    // Cheque
    jsonCheque.put("chequeNumber", "123456");
    jsonCheque.put("bankCode", "icic0000234");
    jsonCheque.put("bankName", "xyz bank");
    jsonCheque.put("bankAccountNo", "1234567890");
    jsonCheque.put("chequeDate", "2019-01-01");   // YYYY-MM-DD

    jsonOptionalParams.put("references", jsonReferences);
    jsonOptionalParams.put("customer", jsonCustomer);

    // Final request
    jsonRequest.put("amount", "123");
    jsonRequest.put("options", jsonOptionalParams);
    jsonRequest.put("cheque", jsonCheque);

    RazorpayAPI.chequeTransaction(this, REQUEST_CODE_CHEQUE, jsonRequest);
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
            "paymentMode": "CHEQUE",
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
        "cheque": {
            "chequeNumber": "123456",
            "bankCode": "ICIC0000298",
            "bankName": "xyz bank",
            "bankAccountNo": "1234567890",
            "chequeDate": "2019-01-01"
        },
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
    if (requestCode != REQUEST_CODE_CHEQUE || data == null || !data.hasExtra("response")) {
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

- Cheque payment must be enabled for your merchant account. If it is not, the call fails with `EZETAP_0000169` (see [Error codes](../errors.md)).
- The bank codes in the sample request and the sample response differ (`icic0000234` and `ICIC0000298`) because the samples were recorded separately. Your response echoes what you sent.
