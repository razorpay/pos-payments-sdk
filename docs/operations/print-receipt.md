# Print a receipt

## Purpose

Two calls print on a device that has a printer:

- `RazorpayAPI.printReceipt()` prints the Razorpay POS receipt (charge slip) of a payment.
- `RazorpayAPI.printBitmap()` prints an image that you supply, for example a custom receipt or invoice.

## When to use

Razorpay POS has a range of Android devices with a built-in printer (for example the PAX A920, the Telpo and the P2000). Use these calls after a payment, on such a device.

## Print the Razorpay POS receipt

### Request

```java
RazorpayAPI.printReceipt(Context context, int requestCode, String transactionId);
```

| Argument | Type | Required | Description |
|---|---|---|---|
| `transactionId` | `String` | Yes | The transaction id of the payment (`result.txn.txnId`). |

The call takes the transaction id directly, not a JSON object.

```java
private static final int REQUEST_CODE_PRINT_RECEIPT = 10028;

private void printReceipt(String txnId) {
    RazorpayAPI.printReceipt(this, REQUEST_CODE_PRINT_RECEIPT, txnId);   // for example "191216054644229E010183561"
}
```

### Response

Success:

```json
{
    "status": "success",
    "message": "Print Success"
}
```

Failure: the usual `fail` envelope. A general error in this call is `EZECLI_323018` ("Error occurred in PRINT RECEIPT").

## Print a custom receipt

### Request

```java
RazorpayAPI.printBitmap(Context context, int requestCode, JSONObject request);
```

| Field | Type | Required | Description |
|---|---|---|---|
| `image.imageData` | string | Yes | The image, Base64-encoded. |
| `image.imageType` | string | Yes | The image format: `JPEG`. SDK 4.01 also recognises `PNG` and `WEBP`. |
| `image.height` | string | No | Optional. |
| `image.weight` | string | No | Optional. Spelled `weight`; keep that spelling. |

Example:

```json
{
    "image": {
        "imageData": "<BASE64_IMAGE>",
        "imageType": "JPEG",
        "height": "",
        "weight": ""
    }
}
```

```java
private static final int REQUEST_CODE_PRINT_BITMAP = 10029;

private void printCustomReceipt(Bitmap bitmap) throws JSONException {
    String encodedImageData = getEncoded64ImageStringFromBitmap(bitmap);   // your own helper

    JSONObject jsonImageObj = new JSONObject();
    jsonImageObj.put("imageData", encodedImageData);
    jsonImageObj.put("imageType", "JPEG");
    jsonImageObj.put("height", "");   // optional
    jsonImageObj.put("weight", "");   // optional

    JSONObject jsonRequest = new JSONObject();
    jsonRequest.put("image", jsonImageObj);

    RazorpayAPI.printBitmap(this, REQUEST_CODE_PRINT_BITMAP, jsonRequest);
}

// One way to build the Base64 string
private String getEncoded64ImageStringFromBitmap(Bitmap bitmap) {
    ByteArrayOutputStream stream = new ByteArrayOutputStream();
    bitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream);
    return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP);
}
```

`getEncoded64ImageStringFromBitmap` is not part of the SDK; the version above is one way to write it.

### Response

Success:

```json
{
    "status": "success",
    "message": "Print Success"
}
```

Failure: the usual `fail` envelope. A general error in this call is `EZECLI_323019` ("Error occurred in PRINT BITMAP").

## Handling the result

Use the request code of the call you made.

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_PRINT_RECEIPT || data == null || !data.hasExtra("response")) {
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

- Print only what you intend to print: the bitmap goes to the printer as it is.
- To send the receipt to the customer instead, see [Send a receipt](send-receipt.md).
