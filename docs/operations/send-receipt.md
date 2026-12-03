# Send a receipt

## Purpose

`RazorpayAPI.sendReceipt()` sends the e-receipt of a payment to the customer, by SMS or e-mail.

## When to use

After a payment, to resend a receipt, or when your flow collects the customer's details only after the payment. If you already know the customer's details when you take the payment, you can pass them in the payment request instead (`options.customer`) and no extra call is needed.

## Request

```java
RazorpayAPI.sendReceipt(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `txnId` | string | Yes | The transaction id of the payment (`result.txn.txnId`). |
| `mobileNo` | string | See note | The customer's mobile number, for an SMS. |
| `email` | string | See note | The customer's e-mail address. |

Send at least one of `mobileNo` and `email`. SDK 4.01 rejects the call if both are missing (`EZECLI_323026`, "Please fill the mobile number") and if `email` is not a valid address (`ERROR_323024`, "Email is invalid").

Example:

```json
{
    "mobileNo": "1234567890",
    "email": "abc@xyz.com",
    "txnId": "191216054644229E010183561"
}
```

```java
private static final int REQUEST_CODE_SEND_RECEIPT = 10027;

private void sendReceipt(String txnId) throws JSONException {
    JSONObject jsonRequest = new JSONObject();
    jsonRequest.put("mobileNo", "1234567890");
    jsonRequest.put("email", "abc@xyz.com");
    jsonRequest.put("txnId", txnId);
    RazorpayAPI.sendReceipt(this, REQUEST_CODE_SEND_RECEIPT, jsonRequest);
}
```

## Response

Success:

```json
{
    "status": "success",
    "message": "Transaction Receipt sent successfully"
}
```

Failure:

```json
{
    "status": "fail",
    "error": {
        "code": "EZECLI_323026",
        "message": "Please fill the mobile number"
    }
}
```

Other errors: `EZECLI_323027` (transaction id missing), `EZECLI_323025` (a general error in the receipt call) and `EZETAP_0000077` (the receipt could not be sent). See [Error codes](../errors.md).

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_SEND_RECEIPT || data == null || !data.hasExtra("response")) {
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

- The success response has the keys `status` and `message`. Use `resultCode == RESULT_OK` to detect success.
- To print a receipt on the device instead, see [Print a receipt](print-receipt.md).
