# Card payment

## Purpose

`RazorpayAPI.cardTransaction()` takes a card payment on the Razorpay POS device. It supports three kinds of card transaction, chosen with the `mode` field: a normal sale, a sale with cashback, and cash at the POS.

## When to use

Use it when your app already knows that the customer pays by card. If the customer should choose the mode, use [Pay](pay.md).

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.cardTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | Amount to charge. |
| `mode` | string | Yes | The type of card transaction: `SALE`, `CASHBACK` or `CASH@POS`. |
| `options` | object | No | Container for the optional fields below. |
| `options.amountCashback` | number | No | Cashback amount. Not allowed in a `SALE`: send `0` or leave it out. |
| `options.amountTip` | number | No | Tip amount. |
| `options.references.reference1` ... `reference7` | string | No | References for the payment. `reference1` is the primary one: keep it unique. Up to 56 characters each. |
| `options.references.additionalReferences` | array of strings | No | Secondary context for the payment. |
| `options.customer.name`, `mobileNo`, `email` | string | No | Customer details, used for the e-receipt. |
| `options.payToAccount` | string | No | An account label provided by Razorpay POS. See [Multi-account](../guides/multi-account.md). |

Minimal example:

```json
{
    "amount": "123",
    "mode": "SALE",
    "options": {
        "amountCashback": 0,
        "amountTip": 0,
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
private static final int REQUEST_CODE_CARD = 10007;

private void doSaleTxn() throws JSONException {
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
    jsonOptionalParams.put("amountCashback", 0.00);   // cannot have cashback in a SALE transaction
    jsonOptionalParams.put("amountTip", 0.00);
    jsonOptionalParams.put("references", jsonReferences);
    jsonOptionalParams.put("customer", jsonCustomer);
    jsonOptionalParams.put("payToAccount", "<ACCOUNT_LABEL>");   // only if Razorpay POS gave you a label

    // Final request
    jsonRequest.put("amount", 123);
    jsonRequest.put("mode", "SALE");                  // SALE | CASHBACK | CASH@POS
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.cardTransaction(this, REQUEST_CODE_CARD, jsonRequest);
}
```

## Response

Success:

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

For a card payment, `result.cardDetails` holds the masked card number, brand, type and issuer, and `result.txn.status` is `AUTHORIZED` when the payment succeeded.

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
    if (requestCode != REQUEST_CODE_CARD || data == null || !data.hasExtra("response")) {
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

- A card payment can be declined for many reasons. The most common codes are on the [Error codes](../errors.md) page, under "Common errors".
- If the response never arrives (the app was killed, the network dropped), use [Check for an incomplete payment](../operations/check-incomplete-payment.md) instead of charging again.
- To charge a service fee to the customer, see [Service fee](../guides/service-fee.md). To restrict a payment to meal cards, see [Meal cards](../guides/meal-cards.md).
- To test failures on the demo environment, see [Testing](../testing.md).
