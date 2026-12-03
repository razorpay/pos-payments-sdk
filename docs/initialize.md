# Initialize

## Purpose

`RazorpayAPI.initialize()` prepares the SDK for payments. It:

- stores the global configuration for the session (merchant name, user, currency, and so on),
- selects the environment, demo or production, from `appMode`,
- selects the merchant account, from the app key you send,
- optionally prepares the device (card reader) with the latest encryption keys from the bank, when `prepareDevice` is `true`.

## When to use

`initialize` is the first call. Call it after the user logs in to your app or, if your app has no login, when the user reaches the home screen. Call it again only after you have called [`close`](operations/close.md).

If you call another API before `initialize`, you get `EZECLI_323006` (device not initialized, call the initialize API).

## Request

```java
RazorpayAPI.initialize(Context context, int requestCode, JSONObject request);
```

| Field | Description | Required |
|---|---|---|
| `appMode` | The environment: `PROD` for production. For testing use `DEMO`. See [DEMO and PROD](#demo-and-prod). | Yes |
| `demoAppKey` | The app key of the demo environment of your merchant account. | Yes, unless `appMode` is `PROD` |
| `prodAppKey` | The app key of the production environment of your merchant account. | Yes, in every mode (see the note below) |
| `merchantName` | Display name of the merchant. | Yes |
| `currencyCode` | Currency code of the payments, for example `INR`. | Yes |
| `userName` | Unique identifier of the user. Recommended: the user's mobile number. | Yes |
| `captureSignature` | `"true"` or `"false"` (a string). Whether to capture an e-signature for payments. | Yes (see the note below) |
| `prepareDevice` | `"true"` or `"false"` (a string). Whether to prepare the device at initialize. If you leave it out, the SDK uses `true`. | No |
| `playStoreHosting` | `true` or `false` (a boolean). For phones on which the POS App is installed from Google Play. See [`playStoreHosting`](#playstorehosting). | No |

Which fields you must send, by mode:

| Field | `appMode` = `DEMO` | `appMode` = `PROD` |
|---|---|---|
| `appMode`, `merchantName`, `currencyCode`, `userName`, `captureSignature` | Required | Required |
| `prodAppKey` | Required | Required |
| `demoAppKey` | Required | Not used (if you send it, it must not be empty) |

> **Note.** `prodAppKey` and `captureSignature` are required in every mode: with the default app-key login, SDK 4.01 rejects the call with `EZECLI_323007` when either is missing, whatever the mode. Empty values are rejected too. If you do not have a production key yet, send a non-empty placeholder in `prodAppKey`: while `appMode` is not `PROD` the SDK does not send it to the POS App. Always send `demoAppKey` when you are not in `PROD` mode, because that is the key the SDK uses (see below).

Example, for testing:

```json
{
    "appMode": "DEMO",
    "demoAppKey": "<YOUR_DEMO_APP_KEY>",
    "prodAppKey": "<YOUR_PROD_APP_KEY>",
    "merchantName": "<MERCHANT_NAME>",
    "userName": "<USER_ID>",
    "currencyCode": "INR",
    "captureSignature": "false",
    "prepareDevice": "false"
}
```

Building the request in Java:

```java
private static final int REQUEST_CODE_INITIALIZE = 10001;

private void initializeSdk() throws JSONException {
    JSONObject request = new JSONObject();
    request.put("appMode", "DEMO");
    request.put("demoAppKey", "<YOUR_DEMO_APP_KEY>");
    request.put("prodAppKey", "<YOUR_PROD_APP_KEY>");
    request.put("merchantName", "<MERCHANT_NAME>");
    request.put("userName", "<USER_ID>");
    request.put("currencyCode", "INR");
    request.put("captureSignature", "false");
    request.put("prepareDevice", "false");
    RazorpayAPI.initialize(this, REQUEST_CODE_INITIALIZE, request);
}
```

SDK 4.01 also accepts `loginType`, `communicationChannel`, `deviceSerial`, `appId`, `versionCode` and `versionName`. They are not covered here. Ask Razorpay POS support before using them.

## DEMO and PROD

This is what SDK 4.01 does with `appMode`, the two app keys and `playStoreHosting`. It was checked in the library code.

**1. The SDK picks the POS App from `appMode`.** The POS App is the app on the device that processes the payment. The SDK compares `appMode` with the text `PROD`, ignoring case:

| `appMode` | POS App package the SDK calls |
|---|---|
| `PROD` | `com.ezetap.service.prod` |
| any other value, for example `DEMO` | `com.ezetap.service.demo` |

The exception is `playStoreHosting`, below.

**2. The SDK sends one app key, chosen by `appMode`.**

| `appMode` | Key sent to the POS App |
|---|---|
| `PROD` | `prodAppKey` |
| any other value | `demoAppKey` |

The SDK does not check that a key belongs to the mode you chose. It only checks that the values are present and not empty.

**3. The SDK passes `appMode` on, unchanged.** The POS App receives the exact text you sent, together with the key, the merchant name and the currency. To choose the package and the key, the SDK distinguishes only `PROD` from everything else.

**4. The POS App and the Razorpay POS servers do the rest.** They decide which environment processes the request and whether the key is valid. If the key does not match the environment, the call fails with a server error, typically `EZETAP_0000073` (invalid credentials).

What this means for you:

- Use `DEMO` with your **demo** key while you test, and `PROD` with your **production** key when you go live. See [Go live](go-live.md).
- Test with the demo device and the demo key you received. Do not test on a device that is set up for production: a payment made there is a real payment.
- `initialize` does not prove that your key is valid when `prepareDevice` is `"false"`. In that case the SDK answers success after local checks only (the configuration is complete and the POS App is installed), without contacting the server. The server checks the key on the next call, usually the first payment. With `prepareDevice` `"true"`, the SDK passes the request on to the POS App at `initialize` time, which prepares the device, so your credentials are exercised earlier.

> **Note.** Use `DEMO` for testing: your demo account lives in the demo environment. To the SDK, `SANDBOX` is just a value other than `PROD`: it targets the demo POS App and the text is passed on. Use `SANDBOX` only if Razorpay POS support tells you to. Other `appMode` values that exist in the library are for Razorpay-internal environments and are not for partners.

### `playStoreHosting`

Set `playStoreHosting` to `true` only on an Android phone on which the POS App is installed from Google Play. In that case the SDK calls the Google Play build of the POS App, `com.ezetap.service.rzp`, and `appMode` plays no part in choosing the package. The SDK still passes `appMode` and the key on.

On Razorpay POS terminals the SDK ignores `playStoreHosting`. It recognises PAX, Basewin, Telpo, Aisino and Verifone terminals.

#### When the POS App is missing

The SDK does not download or install the POS App. If the POS App is not installed when you make a call:

- On a phone with `playStoreHosting` set to `true`, the SDK shows the dialog "Razorpay POS Service App Required" (the SDK's own text, quoted as it is; see [Naming](naming.md)). **Proceed** opens the POS App's page on Google Play, and the call returns `EZECLI_323049`. **Cancel** returns `EZECLI_323003`.
- Otherwise, the call returns `EZECLI_323049` ("Razorpay POS App is not installed on this device") straight away.

In both cases your app receives the error in `onActivityResult`. Install the POS App, then make the call again.

## Response

Success (the exact `message` text varies with `prepareDevice`, for example `Initialize successful.` or `Initialize device successful.`; do not match on it):

```json
{
    "status": "success",
    "error": "",
    "result": {
        "message": "Initialize successful."
    }
}
```

Failure, for example when a mandatory field is missing:

```json
{
    "status": "fail",
    "error": {
        "code": "EZECLI_323007",
        "message": "Mandatory parameters are missing"
    }
}
```

Errors you can meet here:

| Code | Meaning |
|---|---|
| `EZECLI_323007` | A mandatory field is missing or empty. |
| `EZECLI_323000` | `EzeAPIActivity` is missing from your merged manifest. |
| `EZECLI_323049` | The POS App is not installed. See [When the POS App is missing](#when-the-pos-app-is-missing). |
| `EZECLI_323003` | The POS App is not installed, and the user cancelled the dialog that offers to open Google Play. |
| `EZECLI_323008` | The SDK failed to initialize the device. |
| `EZETAP_0000073` | Invalid credentials: the key does not match the environment, or is wrong. |

All codes are in [Error codes](errors.md).

## Handling the result

```java
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode != REQUEST_CODE_INITIALIZE || data == null || !data.hasExtra("response")) {
        return;
    }
    try {
        JSONObject response = new JSONObject(data.getStringExtra("response"));
        if (resultCode == RESULT_OK) {
            // The SDK is initialized. Go on with your action, for example enable the Pay button.
        } else {
            JSONObject error = response.getJSONObject("error");
            String code = error.getString("code");
            String message = error.getString("message");
            // Tell the user, and fix the configuration if the code is EZECLI_323007.
        }
    } catch (JSONException e) {
        // The response was not valid JSON.
    }
}
```

## Notes

- `initialize` and [`close`](operations/close.md) are a pair. After `close` you must call `initialize` again.
- The `Context` you pass must be an `Activity`. See [Getting started](getting-started.md#the-calling-convention).
- `prepareDevice` is also a separate call, `RazorpayAPI.prepareDevice(Context, int)`. See the [API reference](api-reference.md).
- Never put real app keys in source control. Read them from configuration that is not committed.
