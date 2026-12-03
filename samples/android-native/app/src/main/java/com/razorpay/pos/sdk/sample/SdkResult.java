package com.razorpay.pos.sdk.sample;

import android.app.Activity;
import android.content.Intent;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Reads the answer the SDK puts in the {@code "response"} extra of the result intent.
 *
 * <pre>
 * success: {"status":"success", "error":"", "result":{ ... "txn":{"txnId":"...","status":"AUTHORIZED"} ... }}
 * failure: {"status":"fail",    "error":{"code":"EZECLI_...","message":"..."}}
 * </pre>
 */
final class SdkResult {

    /** The SDK reported success ({@code RESULT_OK}). For payments also check {@link #isAuthorized()}. */
    final boolean success;
    /** Transaction id, when the response carries one (payments). */
    final String txnId;
    /** Transaction status, e.g. "AUTHORIZED", when the response carries one (payments). */
    final String txnStatus;
    /** Human-readable summary: the error code and message, or the raw response. */
    final String message;

    private SdkResult(boolean success, String txnId, String txnStatus, String message) {
        this.success = success;
        this.txnId = txnId;
        this.txnStatus = txnStatus;
        this.message = message;
    }

    /** A payment counts as paid only when its status is AUTHORIZED. */
    boolean isAuthorized() {
        return success && "AUTHORIZED".equalsIgnoreCase(txnStatus);
    }

    static SdkResult from(int resultCode, Intent data) {
        String raw = data == null ? null : data.getStringExtra("response");
        if (raw == null) {
            return new SdkResult(false, null, null, "No response from the SDK");
        }
        boolean ok = resultCode == Activity.RESULT_OK;
        try {
            JSONObject json = new JSONObject(raw);
            if (!ok) {
                JSONObject error = json.optJSONObject("error");
                String text = error == null ? raw : error.optString("code") + ": " + error.optString("message");
                return new SdkResult(false, null, null, text);
            }
            JSONObject result = json.optJSONObject("result");
            JSONObject txn = result == null ? null : result.optJSONObject("txn");
            String txnId = txn == null ? null : txn.optString("txnId", null);
            String txnStatus = txn == null ? null : txn.optString("status", null);
            return new SdkResult(true, txnId, txnStatus, json.toString(2));
        } catch (JSONException e) {
            return new SdkResult(false, null, null, "Unreadable response: " + raw);
        }
    }
}
