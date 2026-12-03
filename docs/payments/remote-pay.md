# Remote payment

## Purpose

`RazorpayAPI.remotePayment()` starts a remote payment. Razorpay POS sends the customer an SMS with a link, and the customer pays through that link.

## When to use

Use it when the customer is not at the device, for example for an order that is paid later or over the phone. The customer's mobile number is how Razorpay POS reaches them, so send it in `options.customer.mobileNo`. If the customer should choose the mode on the device, use [Pay](pay.md).

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.remotePayment(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | Amount to collect. |
| `options.references.reference1` ... `reference7` | string | No | References for the payment. `reference1` is the primary one: keep it unique. Up to 56 characters each. |
| `options.references.additionalReferences` | array of strings | No | Secondary context for the payment. |
| `options.customer.name`, `mobileNo`, `email` | string | No | Customer details. The SMS with the payment link goes to the customer, so provide `mobileNo`. |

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
private static final int REQUEST_CODE_REMOTE_PAY = 10016;

private void doRemotePayTxn() throws JSONException {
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

    RazorpayAPI.remotePayment(this, REQUEST_CODE_REMOTE_PAY, jsonRequest);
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
            "txnId": "181212072035471E020064191",
            "txnDate": "1544619035000",
            "amount": "123",
            "amountOriginal": "123",
            "amountCashBack": "",
            "amountAdditional": "",
            "currencyCode": "INR",
            "paymentMode": "CNP",
            "authCode": "350572110",
            "deviceSerial": "",
            "mid": "",
            "tid": "",
            "emiId": "",
            "signReqd": "false",
            "status": "AUTHORIZED",
            "txnType": "REMOTE_PAY",
            "settlementStatus": "SETTLED",
            "postingDate": "1544619035000",
            "rrNumber": "117538341",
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
            "receiptDate": "2018-12-12T12:50:36+0530",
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
        "upi": "",
        "card": {
            "maskedCardNo": "",
            "cardBrand": "",
            "cardType": "",
            "cardIssuer": ""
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
    if (requestCode != REQUEST_CODE_REMOTE_PAY || data == null || !data.hasExtra("response")) {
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

- The payment mode in the response is `CNP` and the transaction type is `REMOTE_PAY`.
- For remote payments SDK 4.01 returns success only when the response carries a transaction id and the status `AUTHORIZED`. Otherwise you get `EZECLI_323009` ("Error occurred during TAKE PAYMENT"), or `EZECLI_323037` if the response could not be read. In both cases the payment may have been started: do not start a second one. Fetch the first one with [Fetch payment details](../operations/payment-details.md) using your `reference1`. See [Handling failures](../guides/handling-failures.md).
- If the response never arrives, use [Check for an incomplete payment](../operations/check-incomplete-payment.md).
