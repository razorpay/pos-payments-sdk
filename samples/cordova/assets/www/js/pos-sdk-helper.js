/*
 * Razorpay POS SDK - Cordova sample.
 *
 * Every SDK call goes through the Cordova bridge:
 *     cordova.exec(success, failure, "EzeAPIPlugin", "<operation>", [request]);
 * "EzeAPIPlugin" is registered in res/xml/config.xml and ships inside the SDK AAR. The response is
 * a JSON string with the envelope {status, result, error}.
 *
 * Credentials are typed into the first four fields of form.html and read when "Initialize" is
 * pressed; they live in the page only (never written to disk, nothing in the source).
 */

// Tiny replacement for the few jQuery calls this sample needs: $("#id").val() / .val(x) / .text(x) / .show() / .hide()
function $(selector) {
	var el = document.querySelector(selector);
	return {
		val: function (v) { if (v === undefined) { return el.value; } el.value = v; return this; },
		text: function (t) { el.textContent = t; return this; },
		show: function () { el.style.display = ''; return this; },
		hide: function () { el.style.display = 'none'; return this; }
	};
}

var transactionID = "";   // id of the last successful transaction, used by void / attach signature

document.addEventListener('backbutton', function (e) {
	e.preventDefault();
	navigator.app.exitApp();
}, false);

function showResult(title, response) {
	$("#formData").hide();
	$("#messageDiv").show();
	$("#messageTag").text(title);
	$("#messageDesc").text("Tap here to do another transaction.\n\n" + JSON.stringify(response));
}

/** Calls one SDK operation. rememberTxn: keep result.txn.txnId of a successful response. */
function callSdk(operation, args, rememberTxn) {
	cordova.exec(
		function (response) {
			if (rememberTxn) {
				transactionID = JSON.parse(response).result.txn.txnId;
			}
			showResult("Transaction successful", response);
		},
		function (response) {
			showResult("Transaction failed", response);
		},
		"EzeAPIPlugin", operation, args);
}

function customer() {
	return { "name": $("#name").val(), "mobileNo": $("#mobile").val(), "email": $("#email").val() };
}

/** Request skeleton shared by all payment operations. cardFields adds the amount/tip keys of card-style requests. */
function paymentRequest(amount, refNum, cardFields) {
	var options = { "references": { "reference1": refNum }, "customer": customer() };
	if (cardFields) {
		options.amountCashback = 0.0;
		options.amountTip = 0.0;
	}
	return { "amount": amount, "options": options };
}

/** Wires a button to a payment operation; reference number and amount are mandatory. */
function bindPayment(buttonId, operation, build) {
	document.getElementById(buttonId).onclick = function () {
		var refNum = $("#referenceNumber").val();
		var amount = $("#amount").val();
		if (refNum != "" && amount != "") {
			callSdk(operation, [build(refNum, amount)], true);
		} else {
			alert("Please fill up mandatory fields.");
		}
	};
}

function bindSimple(buttonId, operation, args) {
	document.getElementById(buttonId).onclick = function () { callSdk(operation, args, false); };
}

function sdkConfig() {
	return {
		"demoAppKey": $("#appKey").val(),   // the same key is sent as demo and prod key, like the native sample:
		"prodAppKey": $("#appKey").val(),   // enter a key that matches the app mode
		"merchantName": $("#merchantName").val(),
		"userName": $("#userName").val(),
		"currencyCode": "INR",
		"appMode": $("#appMode").val(),     // DEMO or PROD
		"captureSignature": "true",
		"prepareDevice": "false"
	};
}

// ---- session -------------------------------------------------------------------------------
document.getElementById('btnInitialize').onclick = function () {
	var config = sdkConfig();
	if (config.demoAppKey == "" || config.merchantName == "" || config.userName == "" || config.appMode == "") {
		alert("Enter app key, merchant name, user name and app mode first.");
	} else {
		callSdk("initialize", [config], false);
	}
};
bindSimple('btnPrepDevice', "prepareDevice", []);
bindSimple('btnLogout', "close", []);               // button label "Logout"
bindSimple('btnUpdate', "checkForUpdates", []);     // check for a new Service App version

document.getElementById('messageDesc').onclick = function () {
	$("#formData").show();
	$("#messageDiv").hide();
	["#referenceNumber", "#amount", "#chqNum", "#bankCode", "#bankName", "#bankAccNum", "#chqDate", "#amountCashBack"]
		.forEach(function (id) { $(id).val(""); });
};

// ---- card transactions (cardTransaction with a mode) ---------------------------------------
bindPayment('btnPaySale', "cardTransaction", function (refNum, amount) {
	var request = paymentRequest(amount, refNum, true);
	request.mode = "SALE";
	return request;
});

document.getElementById('btnPayCashback').onclick = function () {
	var refNum = $("#referenceNumber").val();
	var amount = $("#amount").val();
	var amountCashback = $("#amountCashBack").val();
	if (refNum != "" && amount != "" && amountCashback != "") {
		var request = paymentRequest(amount, refNum, true);
		request.mode = "CASHBACK";
		request.options.amountCashback = amountCashback;
		callSdk("cardTransaction", [request], true);
	} else {
		alert("Please fill up mandatory fields.");
	}
};

document.getElementById('btnPayCashAtPOS').onclick = function () {
	var refNum = $("#referenceNumber").val();
	var amountCashback = $("#amountCashBack").val();
	if (refNum != "" && amountCashback != "") {
		var request = paymentRequest(0.00, refNum, true);
		request.mode = "CASH@POS";
		request.options.amountCashback = amountCashback;
		callSdk("cardTransaction", [request], true);
	} else {
		alert("Reference number and Cash Back Amount are the mandatory fields for Cash@POS transaction.");
	}
};

// ---- other payment modes -------------------------------------------------------------------
bindPayment('btnPayByCash', "cashTransaction", function (refNum, amount) {
	return paymentRequest(amount, refNum, false);
});
bindPayment('btnWalletTxn', "walletTransaction", function (refNum, amount) {
	return paymentRequest(amount, refNum, false);
});
bindPayment('btnGenericPay', "pay", function (refNum, amount) {
	return paymentRequest(amount, refNum, true);
});
bindPayment('btnUpiPay', "upiTransaction", function (refNum, amount) {
	return paymentRequest(amount, refNum, true);
});
bindPayment('btnRemotePay', "remotePayment", function (refNum, amount) {
	return paymentRequest(amount, refNum, true);
});
bindPayment('btnQrCodePay', "qrCodeTransaction", function (refNum, amount) {
	return paymentRequest(amount, refNum, true);
});
bindPayment('btnNormalEMIPay', "normalEMI", function (refNum, amount) {   // bridge action name, EzeAPI method: normalEMITransaction
	return paymentRequest(amount, refNum, true);
});
bindPayment('btnBrandEMIPay', "brandEMI", function (refNum, amount) {      // bridge action name, EzeAPI method: brandEMITransaction
	var request = paymentRequest(amount, refNum, true);
	request.options.productDetails = { "brand": $("#brand").val(), "SKUCode": $("#SKU").val(), "serial": $("#serial").val() };
	return request;
});

document.getElementById('btnChqTxn').onclick = function () {
	var refNum = $("#referenceNumber").val();
	var amount = $("#amount").val();
	var chqNum = $("#chqNum").val();
	var bankCode = $("#bankCode").val();
	var bankName = $("#bankName").val();
	var bankAcNum = $("#bankAccNum").val();
	var chqDate = $("#chqDate").val();
	if (refNum != "" && amount != "" && chqNum != "" && bankCode != "" && bankName != "" && bankAcNum != "" && chqDate != "") {
		var request = paymentRequest(amount, refNum, false);
		request.cheque = {
			"chequeNumber": chqNum,
			"bankCode": bankCode,
			"bankName": bankName,
			"bankAccountNo": bankAcNum,
			"chequeDate": chqDate
		};
		request.userName = $("#userName").val();
		callSdk("chequeTransaction", [request], true);
	} else {
		alert("Please fill up mandatory fields.");
	}
};

// ---- after a transaction -------------------------------------------------------------------
document.getElementById('btnTransactionHistory').onclick = function () {
	var request = {
		"agentName": $("#userName").val(),
		"startDate": "1/1/2015",
		"endDate": "12/31/2015",
		"txnType": "cash",
		"txnStatus": "void"
	};
	callSdk("searchTransaction", [request], false);
};

document.getElementById('btnVoidTransaction').onclick = function () {
	if (transactionID == "") {
		alert("Unable to find transaction ID, please make a transaction.");
	} else {
		callSdk("voidTransaction", [transactionID], false);
	}
};

document.getElementById('btnAttachSignature').onclick = function () {
	if (transactionID == "") {
		alert("Unable to find transaction ID, please make a transaction.");
	} else {
		// Optional: "tipAmount" and an "image" block {imageData (Base64), imageType, height, weight}.
		callSdk("attachSignature", [{ "txnId": transactionID }], false);
	}
};
