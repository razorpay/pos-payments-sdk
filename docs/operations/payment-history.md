# Fetch payment history

## Purpose

`RazorpayAPI.searchTransaction()` returns a list of payments that match a search: by user and date. Use it to build a view of the payments for a given day in your app.

## When to use

When your app shows a list of payments, for example today's payments of one agent.

## Request

```java
RazorpayAPI.searchTransaction(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `agentName` | string | Yes | The user whose payments you want. This is the `userName` you sent to [`initialize`](../initialize.md). |
| `startDate` | string | Yes | First day of the search, in the format `YYYY-MM-DD`. |
| `endDate` | string | Yes | Last day of the search, in the format `YYYY-MM-DD`. |

Send all three fields. SDK 4.01 also reads a `saveLocally` flag.

Example:

```json
{
    "agentName": "<USER_NAME>",
    "startDate": "2018-05-03",
    "endDate": "2018-05-03"
}
```

```java
private static final int REQUEST_CODE_SEARCH = 10011;

private void fetchHistory() throws JSONException {
    JSONObject jsonRequest = new JSONObject();
    jsonRequest.put("agentName", "Agent Name");
    jsonRequest.put("startDate", "2018-05-03");
    jsonRequest.put("endDate", "2018-05-03");
    RazorpayAPI.searchTransaction(this, REQUEST_CODE_SEARCH, jsonRequest);
}
```

## Response

The response contains an array of the payments that match. The structure is:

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

Failure: the usual `fail` envelope. A general error in this call is `EZECLI_323010` ("Error occurred in Transaction History").

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_SEARCH || data == null || !data.hasExtra("response")) {
        return;
    }
    try {
        JSONObject response = new JSONObject(data.getStringExtra("response"));
        if (resultCode == RESULT_OK) {
            JSONArray payments = response.getJSONObject("result").getJSONArray("data");
            // Show the list.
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

- To show the history in the POS App's own screen instead, SDK 4.01 has `RazorpayAPI.displayTransactionHistory`: see the [API reference](../api-reference.md).
- To fetch one payment by your reference, use [Fetch payment details](payment-details.md).
