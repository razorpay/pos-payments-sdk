# Close the SDK

## Purpose

`RazorpayAPI.close()` ends the SDK session. It clears the configuration that `initialize` set, closes the connection to the server, releases the device and exits the SDK. It is the inverse of [`initialize`](../initialize.md).

## When to use

Call it before the user logs out of your app, or before your app exits. It is the last operation you invoke on the SDK. It is recommended but not mandatory. If you call it, you must call [`initialize`](../initialize.md) again before the next payment.

## Request

```java
RazorpayAPI.close(Context context, int requestCode);
```

The call has no request fields.

```java
private static final int REQUEST_CODE_CLOSE = 10003;

private void closeSdk() {
    RazorpayAPI.close(this, REQUEST_CODE_CLOSE);
}
```

## Response

Success:

```json
{
    "error": "",
    "status": "success",
    "result": {
        "message": "User logged out successfully"
    }
}
```

Failure: the usual `fail` envelope. A general error in this call is `RZPCLI_323014` ("Error occurred in LOGOUT").

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_CLOSE || data == null || !data.hasExtra("response")) {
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

- After `close`, any other call fails with `RZPCLI_323006` until you call `initialize` again.
