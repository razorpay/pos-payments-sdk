# Accepting meal cards

## Purpose

This guide explains how to accept meal cards (for example Sodexo cards) on a Razorpay POS device and how to limit a payment to meal items.

## When to use

When some or all of the items you sell are meal items and you want Razorpay POS to allow or refuse meal-card payments depending on the items in the sale.

## Request

Add the field `itemType` to the card payment request, inside `options.appData`. Its value is `MEAL` or `NON_MEAL`.

```java
RazorpayAPI.cardTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `amount` | number or string | Yes | Amount to charge. |
| `mode` | string | Yes | `SALE` |
| `options.appData.itemType` | string | No | `MEAL` or `NON_MEAL`. |
| `options.references`, `options.customer` | object | No | As in [Card payment](../payments/card.md). |

What `itemType` does:

- `MEAL`: Razorpay POS allows the meal-card payment. With `NON_MEAL` the meal-card payment fails.
- If you do not send `itemType`, Razorpay POS applies no restriction and the payment is allowed.

Set the value from the type of items in the payment on your side.

Example:

```json
{
    "amount": 100.00,
    "mode": "SALE",
    "options": {
        "references": {
            "reference1": "Bill No123",
            "additionalReferences": ["addRef_xx1", "addRef_xx2"]
        },
        "customer": {
            "mobileNo": "9999999999",
            "email": "customer@xyz.com"
        },
        "appData": {
            "itemType": "MEAL"
        }
    }
}
```

Building the request and calling the API:

```java
private static final int REQUEST_CODE_SALE_TXN = 10007;

private void doMealCardSale() throws JSONException {
    JSONObject jsonRequest = new JSONObject();
    JSONObject jsonOptionalParams = new JSONObject();
    JSONObject jsonReferences = new JSONObject();
    JSONObject jsonCustomer = new JSONObject();

    // Amount (mandatory) and mode
    jsonRequest.put("amount", 100.00);
    jsonRequest.put("mode", "SALE");

    // The item type
    JSONObject appData = new JSONObject();
    appData.put("itemType", "MEAL");
    jsonOptionalParams.put("appData", appData);

    // Customer (optional)
    jsonCustomer.put("mobileNo", "9999999999");
    jsonCustomer.put("email", "customer@xyz.com");
    jsonOptionalParams.put("customer", jsonCustomer);

    // References (optional); reference2 and reference3 can be used as well
    jsonReferences.put("reference1", "Bill No123");

    JSONArray array = new JSONArray();
    array.put("addRef_xx1");
    array.put("addRef_xx2");
    jsonReferences.put("additionalReferences", array);

    jsonOptionalParams.put("references", jsonReferences);

    // Final request
    jsonRequest.put("options", jsonOptionalParams);

    RazorpayAPI.cardTransaction(this, REQUEST_CODE_SALE_TXN, jsonRequest);
}
```

## Response

The response is the same as for a [card payment](../payments/card.md#response).

## Handling the result

Handle the result as in [Card payment](../payments/card.md#handling-the-result).

## Notes

- To accept meal cards, ask Razorpay POS to enable them: Razorpay POS facilitates this on its devices.
