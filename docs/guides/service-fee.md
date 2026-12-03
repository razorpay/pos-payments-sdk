# Service fee

## Purpose

This guide explains how to take a card payment where the customer pays a service (convenience) fee on top of the amount.

## When to use

A convenience fee is charged either to the merchant or to the consumer who pays by card. It is paid to the bank that receives the money. Use this guide for the case where the consumer pays it.

## Background

When an acquirer bank gives a merchant the ability to take card payments, it charges the merchant a set of fees. The rate is negotiated between the merchant and the bank. This charge is called the merchant discount rate (MDR).

**Scenario 1: the merchant pays the charge to the bank.** The consumer shops for 2000 INR and pays 2000 INR by card. If the MDR is 1% (an example only), the merchant receives 1980 and 20 goes to the bank.

**Scenario 2: the consumer pays the merchant's fee.** Some merchants do not want to pay the charge, so it is charged to the customer. You typically see this with government bodies, where the consumer pays a small amount on top of the price of the service.

For scenario 2, Razorpay POS configures the back end so that the right transaction amount, including the fee, is charged to the consumer. The fee must be agreed with Razorpay POS first.

## Request

Create two buttons in your app, one for **debit card** and one for **credit card**, and send the choice in `options.paymentBy`. All calculations, and the amount shown to the customer, are done by Razorpay POS according to your agreement.

```java
RazorpayAPI.cardTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | The amount of the sale, before the fee. |
| `mode` | string | Yes | `SALE` |
| `options.paymentBy` | string | Yes, when a fee applies | `CREDIT`, `DEBIT` or `ANY`. |
| `options.amountCashback` | number | No | Not allowed in a `SALE`: send `0` or leave it out. |
| `options.amountTip` | number | No | Tip amount. |
| `options.references`, `options.customer` | object | No | As in [Card payment](../payments/card.md). |

> **Note.** The field is called `paymentBy`, not `payment_by`.

Example:

```json
{
    "amount": "123",
    "mode": "SALE",
    "options": {
        "paymentBy": "CREDIT",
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
private static final int REQUEST_CODE_SALE_TXN = 10007;

private void doSaleWithServiceFee() throws JSONException {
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

    // Used to calculate the service fee
    jsonOptionalParams.put("paymentBy", "CREDIT");   // CREDIT | DEBIT | ANY

    // Final request
    jsonRequest.put("amount", 123);
    jsonRequest.put("mode", "SALE");
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.cardTransaction(this, REQUEST_CODE_SALE_TXN, jsonRequest);
}
```

## Response

The response is the same as for a [card payment](../payments/card.md#response). The `serviceFeeAmount` field of `result.txn` carries the service fee amount.

## Handling the result

Handle the result as in [Card payment](../payments/card.md#handling-the-result).

## Notes

- The fee must be set up on your merchant account before you can use `paymentBy`.
- No sample response for a payment with a fee is shown here. Test it on the demo environment to see how `amount`, `amountOriginal` and `serviceFeeAmount` are filled.
