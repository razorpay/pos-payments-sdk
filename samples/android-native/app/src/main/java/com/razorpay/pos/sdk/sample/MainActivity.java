package com.razorpay.pos.sdk.sample;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import org.json.JSONException;

import java.util.Locale;

/**
 * Minimal Razorpay POS SDK integration: initialize, pay, look up, void, print, close.
 * Read {@link PosSdk} for the requests and {@link SdkResult} for the response handling.
 */
public class MainActivity extends Activity {

    private PosSdk sdk;
    private EditText amountInput;
    private TextView logView;

    /** Reference and transaction id of the last payment, used by the buttons below Pay. */
    private String lastOrderId;
    private String lastTxnId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sdk = new PosSdk(this);
        amountInput = findViewById(R.id.amount);
        logView = findViewById(R.id.log);

        findViewById(R.id.initialize).setOnClickListener(v -> initialize());
        findViewById(R.id.pay).setOnClickListener(v -> pay());
        findViewById(R.id.details).setOnClickListener(v -> getPaymentDetails());
        findViewById(R.id.voidPayment).setOnClickListener(v -> voidPayment());
        findViewById(R.id.print).setOnClickListener(v -> printReceipt());
        findViewById(R.id.close).setOnClickListener(v -> sdk.close());
    }

    // --- Button actions ----------------------------------------------------------------------

    private void initialize() {
        try {
            sdk.initialize(BuildConfig.APP_MODE, BuildConfig.DEMO_APP_KEY, BuildConfig.PROD_APP_KEY,
                    BuildConfig.MERCHANT_NAME, BuildConfig.USER_NAME);
        } catch (JSONException e) {
            log("Could not build the request: " + e.getMessage());
        }
    }

    private void pay() {
        try {
            double amount = Double.parseDouble(amountInput.getText().toString());
            lastOrderId = "order-" + System.currentTimeMillis();   // reference1 must be unique
            sdk.pay(amount, lastOrderId);
        } catch (NumberFormatException | JSONException e) {
            log("Enter a valid amount");
        }
    }

    private void getPaymentDetails() {
        if (lastOrderId == null) {
            log("Make a payment first");
            return;
        }
        try {
            sdk.getPaymentDetails(lastOrderId);
        } catch (JSONException e) {
            log("Could not build the request: " + e.getMessage());
        }
    }

    private void voidPayment() {
        if (lastTxnId != null) {
            sdk.voidPayment(lastTxnId);
        } else {
            log("Make a successful payment first");
        }
    }

    private void printReceipt() {
        if (lastTxnId != null) {
            sdk.printReceipt(lastTxnId);
        } else {
            log("Make a successful payment first");
        }
    }

    // --- The SDK answers here ----------------------------------------------------------------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        SdkResult result = SdkResult.from(resultCode, data);

        if (requestCode == PosSdk.REQ_PAY) {
            if (result.isAuthorized()) {
                lastTxnId = result.txnId;
                log("Payment AUTHORIZED, transaction " + lastTxnId);
            } else {
                log("Payment not completed: " + result.message);
            }
            return;
        }
        log(String.format(Locale.US, "%s %s%n%s", nameOf(requestCode),
                result.success ? "OK" : "FAILED", result.message));
    }

    private static String nameOf(int requestCode) {
        switch (requestCode) {
            case PosSdk.REQ_INITIALIZE:
                return "Initialize";
            case PosSdk.REQ_PAYMENT_DETAILS:
                return "Payment details";
            case PosSdk.REQ_VOID:
                return "Void";
            case PosSdk.REQ_PRINT_RECEIPT:
                return "Print receipt";
            case PosSdk.REQ_CLOSE:
                return "Close";
            default:
                return "Request " + requestCode;
        }
    }

    private void log(String line) {
        logView.setText(line + "\n\n" + logView.getText());
    }
}
