package com.razorpay.pos.reactnative;

import static com.razorpay.pos.reactnative.RequestCodes.ATTACH_SIGNATURE_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.BRAND_EMI_TRANSACTION_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.CHECK_INCOMPLETE_TRANSACTION_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.CLOSE_SESSION_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.CONFIRM_PRE_AUTH_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.GENERIC_TRANSACTION_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.GET_TRANSACTION_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.INITIALIZE_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.NORMAL_EMI_TRANSACTION_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.PREPARE_DEVICE_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.PRE_AUTH_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.PRINT_BITMAP_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.PRINT_RECEIPT_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.RELEASE_PRE_AUTH_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.SEARCH_TRANSACTION_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.SEND_RECEIPT_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.SERVICE_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.STOP_PAYMENT_REQUEST_CODE;
import static com.razorpay.pos.reactnative.RequestCodes.VOID_TRANSACTION_REQUEST_CODE;

import android.app.Activity;
import android.content.Intent;
import android.util.SparseArray;

import com.eze.api.EzeAPI;
import com.facebook.react.bridge.ActivityEventListener;
import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * React Native bridge for the Razorpay POS SDK (com.eze.api.EzeAPI).
 *
 * Every method takes its request as a JSON string (use JSON.stringify in JavaScript) and returns a
 * Promise that resolves with the SDK's JSON response string ({status, result, error}). A call is
 * identified by its request code, so one pending call per operation is tracked; starting the same
 * operation while it is still pending rejects the new call (E_IN_PROGRESS) and leaves the running
 * one alone: the SDK answers every call of an operation with the same request code, so two calls
 * in flight could not be told apart.
 */
public class RNRazorpayPosSdkModule extends ReactContextBaseJavaModule implements ActivityEventListener {

    private static final String RESPONSE_EXTRA = "response";

    /** Pending JS promises by request code. */
    private final SparseArray<Promise> pending = new SparseArray<>();

    public RNRazorpayPosSdkModule(ReactApplicationContext reactContext) {
        super(reactContext);
        reactContext.addActivityEventListener(this);
    }

    @Override
    public String getName() {
        return "RNRazorpayPosSdk";
    }

    /** Initialize the SDK. requestObject: the initialize request as defined in the API documentation. */
    @ReactMethod
    public void initialize(String requestObject, Promise promise) {
        Activity activity = begin(INITIALIZE_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.initialize(activity, INITIALIZE_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(INITIALIZE_REQUEST_CODE, e);
        }
    }

    /** Prepare the card reader before any transaction. */
    @ReactMethod
    public void prepareDevice(Promise promise) {
        Activity activity = begin(PREPARE_DEVICE_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.prepareDevice(activity, PREPARE_DEVICE_REQUEST_CODE);
        } catch (Exception e) {
            fail(PREPARE_DEVICE_REQUEST_CODE, e);
        }
    }

    /** Send the transaction receipt to the given mobile number / e-mail address. */
    @ReactMethod
    public void sendReceipt(String requestObject, Promise promise) {
        Activity activity = begin(SEND_RECEIPT_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.sendReceipt(activity, SEND_RECEIPT_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(SEND_RECEIPT_REQUEST_CODE, e);
        }
    }

    @ReactMethod
    public void serviceRequest(String requestObject, Promise promise) {
        Activity activity = begin(SERVICE_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.serviceRequest(activity, SERVICE_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(SERVICE_REQUEST_CODE, e);
        }
    }

    /** Search transaction(s). */
    @ReactMethod
    public void searchTransaction(String requestObject, Promise promise) {
        Activity activity = begin(SEARCH_TRANSACTION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.searchTransaction(activity, SEARCH_TRANSACTION_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(SEARCH_TRANSACTION_REQUEST_CODE, e);
        }
    }

    /** Get the details of a transaction, e.g. {"references":{"reference1":"..."}}. */
    @ReactMethod
    public void getTransaction(String requestObject, Promise promise) {
        Activity activity = begin(GET_TRANSACTION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.getTransaction(activity, GET_TRANSACTION_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(GET_TRANSACTION_REQUEST_CODE, e);
        }
    }

    /**
     * Check whether a previous card transaction is still pending (no response received, or the app
     * crashed after the transaction started). The SDK also checks at the next API call; calling this
     * after login is recommended. json may be null.
     */
    @ReactMethod
    public void checkForIncompleteTransaction(String json, Promise promise) {
        Activity activity = begin(CHECK_INCOMPLETE_TRANSACTION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.checkForIncompleteTransaction(activity, CHECK_INCOMPLETE_TRANSACTION_REQUEST_CODE,
                    json != null ? new JSONObject(json) : (JSONObject) null);
        } catch (Exception e) {
            fail(CHECK_INCOMPLETE_TRANSACTION_REQUEST_CODE, e);
        }
    }

    /** Void a transaction by its id. */
    @ReactMethod
    public void voidTransaction(String transactionID, Promise promise) {
        Activity activity = begin(VOID_TRANSACTION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.voidTransaction(activity, VOID_TRANSACTION_REQUEST_CODE, transactionID);
        } catch (Exception e) {
            fail(VOID_TRANSACTION_REQUEST_CODE, e);
        }
    }

    /** Attach the customer's signature to a transaction. */
    @ReactMethod
    public void attachSignature(String requestObject, Promise promise) {
        Activity activity = begin(ATTACH_SIGNATURE_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.attachSignature(activity, ATTACH_SIGNATURE_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(ATTACH_SIGNATURE_REQUEST_CODE, e);
        }
    }

    /** Start a payment; the request's "paymentMode" selects card, UPI, cash, ... */
    @ReactMethod
    public void pay(String requestObject, Promise promise) {
        Activity activity = begin(GENERIC_TRANSACTION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.pay(activity, GENERIC_TRANSACTION_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(GENERIC_TRANSACTION_REQUEST_CODE, e);
        }
    }

    /** Start a Brand EMI transaction. */
    @ReactMethod
    public void brandEMITransaction(String requestObject, Promise promise) {
        Activity activity = begin(BRAND_EMI_TRANSACTION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.brandEMITransaction(activity, BRAND_EMI_TRANSACTION_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(BRAND_EMI_TRANSACTION_REQUEST_CODE, e);
        }
    }

    /** Start a Normal EMI transaction. */
    @ReactMethod
    public void normalEMITransaction(String requestObject, Promise promise) {
        Activity activity = begin(NORMAL_EMI_TRANSACTION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.normalEMITransaction(activity, NORMAL_EMI_TRANSACTION_REQUEST_CODE, new JSONObject(requestObject));
        } catch (Exception e) {
            fail(NORMAL_EMI_TRANSACTION_REQUEST_CODE, e);
        }
    }

    /** Print the receipt of a transaction. */
    @ReactMethod
    public void printReceipt(String transactionID, Promise promise) {
        Activity activity = begin(PRINT_RECEIPT_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.printReceipt(activity, PRINT_RECEIPT_REQUEST_CODE, transactionID);
        } catch (Exception e) {
            fail(PRINT_RECEIPT_REQUEST_CODE, e);
        }
    }

    /** Print a screenshot of the current screen. Whatever is visible is sent to the printer. */
    @ReactMethod
    public void printBitmap(Promise promise) {
        final Activity activity = begin(PRINT_BITMAP_REQUEST_CODE, promise);
        if (activity == null) return;
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject image = new JSONObject();
                    image.put("imageData", Utils.loadBitmapBase64EncodedFromView(activity));
                    image.put("imageType", "JPEG");
                    image.put("height", "");// optional
                    image.put("weight", "");// optional
                    JSONObject request = new JSONObject();
                    request.put("image", image);
                    EzeAPI.printBitmap(activity, PRINT_BITMAP_REQUEST_CODE, request);
                } catch (Exception e) {
                    fail(PRINT_BITMAP_REQUEST_CODE, e);
                }
            }
        });
    }

    /** Close the SDK session (logout). */
    @ReactMethod
    public void close(Promise promise) {
        Activity activity = begin(CLOSE_SESSION_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.close(activity, CLOSE_SESSION_REQUEST_CODE);
        } catch (Exception e) {
            fail(CLOSE_SESSION_REQUEST_CODE, e);
        }
    }

    /** Pre-authorization: initiate. */
    @ReactMethod
    public void preAuth(String jsonObject, Promise promise) {
        Activity activity = begin(PRE_AUTH_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.preAuth(activity, PRE_AUTH_REQUEST_CODE, new JSONObject(jsonObject));
        } catch (Exception e) {
            fail(PRE_AUTH_REQUEST_CODE, e);
        }
    }

    /** Pre-authorization: confirm. */
    @ReactMethod
    public void confirmPreAuth(String jsonObject, Promise promise) {
        Activity activity = begin(CONFIRM_PRE_AUTH_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.confirmPreAuth(activity, CONFIRM_PRE_AUTH_REQUEST_CODE, new JSONObject(jsonObject));
        } catch (Exception e) {
            fail(CONFIRM_PRE_AUTH_REQUEST_CODE, e);
        }
    }

    /** Pre-authorization: release. */
    @ReactMethod
    public void releasePreAuth(String jsonObject, Promise promise) {
        Activity activity = begin(RELEASE_PRE_AUTH_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.releasePreAuth(activity, RELEASE_PRE_AUTH_REQUEST_CODE, new JSONObject(jsonObject));
        } catch (Exception e) {
            fail(RELEASE_PRE_AUTH_REQUEST_CODE, e);
        }
    }

    /** Stop payments in progress, e.g. {"txnIds":["..."]}. */
    @ReactMethod
    public void stopPayment(String jsonObject, Promise promise) {
        Activity activity = begin(STOP_PAYMENT_REQUEST_CODE, promise);
        if (activity == null) return;
        try {
            EzeAPI.stopPayment(activity, STOP_PAYMENT_REQUEST_CODE, new JSONObject(jsonObject));
        } catch (Exception e) {
            fail(STOP_PAYMENT_REQUEST_CODE, e);
        }
    }

    // ------------------------------------------------------------------------------------------
    // Promise bookkeeping
    // ------------------------------------------------------------------------------------------

    /**
     * Registers the promise for a request code and returns the current Activity, or rejects the
     * promise and returns null when the app has no foreground Activity.
     */
    private Activity begin(int requestCode, Promise promise) {
        Activity activity = getCurrentActivity();
        if (activity == null) {
            promise.reject("E_NO_ACTIVITY", new Exception("No foreground Activity to start the SDK from"));
            return null;
        }
        boolean busy;
        synchronized (pending) {
            busy = pending.get(requestCode) != null;
            if (!busy) {
                pending.put(requestCode, promise);
            }
        }
        if (busy) {
            promise.reject("E_IN_PROGRESS", new Exception("The same SDK operation is already running"));
            return null;
        }
        return activity;
    }

    private Promise take(int requestCode) {
        synchronized (pending) {
            Promise promise = pending.get(requestCode);
            pending.remove(requestCode);
            return promise;
        }
    }

    private void fail(int requestCode, Exception e) {
        Promise promise = take(requestCode);
        if (promise != null) {
            promise.reject(e instanceof JSONException ? "E_INVALID_REQUEST" : "E_SDK_CALL", e);
        }
    }

    // ------------------------------------------------------------------------------------------
    // ActivityEventListener. The three methods below are declared without @Override on purpose:
    // the plugin is compiled against an old React Native, whose listener has the 3-argument
    // onActivityResult only, while apps run it on newer versions that call the 4-argument one and
    // onNewIntent.
    // ------------------------------------------------------------------------------------------

    public void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        onActivityResult(requestCode, resultCode, data);
    }

    public void onNewIntent(Intent intent) {
        // not used
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Promise promise = take(requestCode);
        if (promise == null) {
            return; // not one of our requests (or already settled)
        }
        // The SDK puts its JSON answer in the "response" extra for RESULT_OK and for a failed
        // RESULT_CANCELED call ({"status":"fail","error":{...}}); both are resolved as-is so that
        // JavaScript can read status/error. Anything else (no data, e.g. back pressed) is rejected.
        String response = data != null ? data.getStringExtra(RESPONSE_EXTRA) : null;
        if (response != null) {
            promise.resolve(response);
        } else if (resultCode == Activity.RESULT_CANCELED) {
            promise.reject("E_CANCELLED", new Exception("The SDK call was cancelled without a response"));
        } else {
            promise.reject(String.valueOf(requestCode), new Exception("The SDK returned no response"));
        }
    }
}
