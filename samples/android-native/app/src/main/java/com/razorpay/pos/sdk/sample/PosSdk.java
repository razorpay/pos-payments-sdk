package com.razorpay.pos.sdk.sample;

import android.app.Activity;

import com.eze.api.RazorpayAPI;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Thin wrapper around the Razorpay POS SDK: builds each JSON request and calls {@link RazorpayAPI}.
 *
 * <p>Every SDK call has the same shape: {@code RazorpayAPI.<call>(activity, requestCode, request)}.
 * The answer is delivered later to {@code Activity.onActivityResult} with the same request code,
 * so each call below uses its own code.
 */
final class PosSdk {

    static final int REQ_INITIALIZE = 1001;
    static final int REQ_PAY = 1002;
    static final int REQ_PAYMENT_DETAILS = 1003;
    static final int REQ_VOID = 1004;
    static final int REQ_PRINT_RECEIPT = 1005;
    static final int REQ_CLOSE = 1006;

    private final Activity activity;

    PosSdk(Activity activity) {
        this.activity = activity;
    }

    /** First call. Selects the environment (appMode) and the merchant account (app key). */
    void initialize(String appMode, String demoAppKey, String prodAppKey,
                    String merchantName, String userName) throws JSONException {
        // The SDK requires prodAppKey in every mode but uses it only when appMode is "PROD".
        // Until you hold a production key, repeat the EXT-DEV key so the request is accepted.
        String prodKey = prodAppKey.isEmpty() ? demoAppKey : prodAppKey;

        JSONObject request = new JSONObject()
                .put("appMode", appMode)                // "PROD" for production, "EXT-DEV" for testing
                .put("demoAppKey", demoAppKey)
                .put("prodAppKey", prodKey)
                .put("merchantName", merchantName)
                .put("userName", userName)
                .put("currencyCode", "INR")
                .put("captureSignature", "false")       // required: "true" asks for an on-screen signature
                .put("prepareDevice", "false");         // "true" also prepares the card reader
        RazorpayAPI.initialize(activity, REQ_INITIALIZE, request);
    }

    /** Universal payment: the customer chooses card, UPI, QR... on the POS device. */
    void pay(double amount, String orderId) throws JSONException {
        JSONObject references = new JSONObject().put("reference1", orderId); // must be unique per payment
        JSONObject options = new JSONObject().put("references", references);
        JSONObject request = new JSONObject().put("amount", amount).put("options", options);
        RazorpayAPI.pay(activity, REQ_PAY, request);
    }

    /** Looks a payment up by the reference you sent in {@link #pay}. */
    void getPaymentDetails(String orderId) throws JSONException {
        JSONObject references = new JSONObject()
                .put("additionalReferences", new JSONArray().put(orderId));
        JSONObject request = new JSONObject()
                .put("options", new JSONObject().put("references", references));
        RazorpayAPI.getTransaction(activity, REQ_PAYMENT_DETAILS, request);
    }

    /** Cancels a same-day payment. Takes the transaction id returned by {@link #pay}. */
    void voidPayment(String txnId) {
        RazorpayAPI.voidTransaction(activity, REQ_VOID, txnId);
    }

    /** Prints the payment receipt on printer-enabled POS devices. */
    void printReceipt(String txnId) {
        RazorpayAPI.printReceipt(activity, REQ_PRINT_RECEIPT, txnId);
    }

    /** Ends the SDK session. Call it when the user logs out of your app. */
    void close() {
        RazorpayAPI.close(activity, REQ_CLOSE);
    }
}
