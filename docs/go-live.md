# Go live

## Purpose

The steps to move your integration from the demo environment to production.

## When to use

When you have finished your integration and testing on the demo environment (see [Testing](testing.md)).

## Steps

Consult the Razorpay POS team first and have your integration verified. Once Razorpay POS has confirmed and tested your integration and the various scenarios, you are eligible to go live. Then:

1. **Get a production device from your bank.** Only for card payments.
2. **Tell Razorpay POS** once the device has been procured.
3. **Get the production app key.** Razorpay POS provides it. Put it in the `prodAppKey` field of your [`initialize`](initialize.md) request.
4. **Change `appMode` from `DEMO` to `PROD`.**
5. **Use the production credentials.** Razorpay POS also shares a user name and password for production. Log in with them and **swipe a Re. 1 transaction** to test.

Contact: **pos-integrations@razorpay.com**.

```java
JSONObject request = new JSONObject();
request.put("appMode", "PROD");
request.put("prodAppKey", "<YOUR_PROD_APP_KEY>");
request.put("demoAppKey", "<YOUR_DEMO_APP_KEY>");   // not used in PROD mode; may stay
request.put("merchantName", "<MERCHANT_NAME>");
request.put("userName", "<USER_ID>");
request.put("currencyCode", "INR");
request.put("captureSignature", "false");
request.put("prepareDevice", "false");
RazorpayAPI.initialize(this, REQUEST_CODE_INITIALIZE, request);
```

## Notes

- **Best practice:** run some Re. 1 test transactions and check the transaction flow, the portal information and so on.
- What the SDK does with `appMode` and the keys is explained in [Initialize](initialize.md#demo-and-prod). In `PROD` mode the SDK calls the production POS App (`com.ezetap.service.prod`) and sends `prodAppKey`.
- Keep your app keys out of source control.
