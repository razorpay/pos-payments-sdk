# Void a payment

## Purpose

`RazorpayAPI.voidTransaction()` cancels a payment before it is settled.

## When to use

When the customer returns the items or the service and you want to refund the money on the same day. Voiding cancels the payment before the money is settled. If settlement has already started, the void does not work: it is meant for same-day refunds.

## Request

```java
RazorpayAPI.voidTransaction(Context context, int requestCode, String transactionId);
```

| Argument | Type | Required | Description |
|---|---|---|---|
| `transactionId` | `String` | Yes | The Razorpay POS transaction id (`result.txn.txnId`) of the payment you want to void. |

The call takes the transaction id directly, not a JSON object.

```java
private static final int REQUEST_CODE_VOID = 10008;

private void voidPayment(String txnId) {
    RazorpayAPI.voidTransaction(this, REQUEST_CODE_VOID, txnId);   // for example "170828120727265E020038133"
}
```

## Response

Success:

```json
{
    "status": "success",
    "message": "Transaction voided"
}
```

SDK 4.01 returns the text `Transaction voided.` with a full stop. Do not match on the text.

Failure:

```json
{
    "status": "fail",
    "error": {
        "code": "EZETAP_0000027",
        "message": "Transaction cannot be voided in its current status."
    }
}
```

Void errors you can meet: `EZETAP_0000027` (cannot be voided in its current status), `EZETAP_0000157` (void not allowed for this transaction), `EZETAP_0000025` and `EZETAP_0000026` (unknown transaction id), and `EZECLI_323013` (a general error in the void call). See [Error codes](../errors.md).

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_VOID || data == null || !data.hasExtra("response")) {
        return;
    }
    try {
        JSONObject response = new JSONObject(data.getStringExtra("response"));
        if (resultCode == RESULT_OK) {
            // Success. Some calls return "message", others "result": see the Response section.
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

- Void only works until the payment is settled. A refund is a different operation: `RazorpayAPI.refundTransaction` exists in SDK 4.01. See the [API reference](../api-reference.md) and ask Razorpay POS support.
- The `voidable` field in the transaction (`result.txn.voidable`) tells you whether a payment can be voided.
- A voided payment does not need a receipt: see [Post-payment actions](../guides/post-payment.md) for the other follow-up calls.
