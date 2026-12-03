# Pay

## Purpose

`RazorpayAPI.pay()` is the universal pay call. One call can take a payment in any of the payment modes that are enabled for your merchant account (card, UPI, QR code, remote pay and so on). You do not need to call a separate method for each mode.

## When to use

Use `pay` when you want the Razorpay POS App to offer the enabled payment modes and let the customer choose. Use one of the mode-specific calls ([card](card.md), [UPI](upi.md), [QR code](qr-code.md), [wallet](wallet.md), [cash](cash.md), [cheque](cheque.md), [remote pay](remote-pay.md)) when your app already knows the mode.

Call [`initialize`](../initialize.md) first.

## Request

```java
RazorpayAPI.pay(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | Amount to collect, in `currencyCode` units. |
| `options` | object | No | Container for all optional fields below. |
| `options.references.reference1` | string | No | Primary reference, for example an order, invoice or receipt number. Make it unique for each payment. Up to 56 characters. |
| `options.references.reference2` ... `reference7` | string | No | Further references. Up to seven references in total (`reference1` to `reference7`). Up to 56 characters each. |
| `options.references.additionalReferences` | array of strings | No | Secondary context, for example items in the order, store location or item type. |
| `options.customer.name` | string | No | Customer name. |
| `options.customer.mobileNo` | string | No | Customer mobile number. Used to send the e-receipt. |
| `options.customer.email` | string | No | Customer e-mail address. Used to send the e-receipt. |

Minimal example:

```json
{
    "amount": 390.00,
    "options": {
        "references": {
            "reference1": "aaaaa",
            "reference2": "bbbbb",
            "reference3": "ccccc",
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
private static final int REQUEST_CODE_PAY = 10015;

private void doPay() throws JSONException {
    JSONObject jsonRequest = new JSONObject();
    JSONObject jsonOptionalParams = new JSONObject();
    JSONObject jsonReferences = new JSONObject();
    JSONObject jsonCustomer = new JSONObject();

    // References
    jsonReferences.put("reference1", "aaaaa");
    jsonReferences.put("reference2", "bbbbb");
    jsonReferences.put("reference3", "ccccc");

    // Additional references
    JSONArray array = new JSONArray();
    array.put("addRef_xx1");
    array.put("addRef_xx2");
    jsonReferences.put("additionalReferences", array);

    // Customer
    jsonCustomer.put("name", "xyz");
    jsonCustomer.put("mobileNo", "1234567890");
    jsonCustomer.put("email", "abc@xyz.com");

    // Optional params
    jsonOptionalParams.put("references", jsonReferences);
    jsonOptionalParams.put("customer", jsonCustomer);

    // Final request
    jsonRequest.put("amount", 390.00);
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.pay(this, REQUEST_CODE_PAY, jsonRequest);
}
```

## Response

The response depends on the payment mode the customer used. This is its base structure:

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

Success, when the customer paid by card:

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

The `status` of the response envelope tells you whether the call worked. For the payment itself, check `result.txn.status`: `AUTHORIZED` means the payment succeeded. The block that is filled in under `result` depends on the mode: `cardDetails` for cards, `upi` for UPI, `cheque` for cheques, `wallet` for wallets.

## Handling the result

As described in [Getting started](../getting-started.md#the-result), the answer arrives in `onActivityResult`.

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_PAY || data == null || !data.hasExtra("response")) {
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

- **`reference1` is the primary reference.** Use a value that is unique for each payment, for example your order number. You can look the payment up later with it: see [Fetch payment details](../operations/payment-details.md). Each reference is limited to 56 characters.
- Up to seven references can be sent (`reference1` to `reference7`). `additionalReferences` carries extra context such as the items of the order or the store location.
- The customer fields are recorded with the payment and are used to send e-receipts. The key for the mobile number is `mobileNo`.
- To preselect a payment mode instead of letting the customer choose, pass `options.paymentMode` with one of `Card`, `Cash`, `Cheque`, `UPI`, `UPI_VOUCHER`, `RemotePay`, `BHARATQR`, `Brand_Offers`, `Brand_EMI`, `Normal_EMI` or `Wallet`. SDK 4.01 reads that key, but it is not listed in the request fields above: test it on the demo environment first.
- Keep the `txnId` from the response. You need it to [void](../operations/void-payment.md) the payment and to [send](../operations/send-receipt.md) or [print](../operations/print-receipt.md) a receipt.
- If the call fails or your app is killed while a payment is running, see [Handling failures](../guides/handling-failures.md) and [Check for an incomplete payment](../operations/check-incomplete-payment.md).
