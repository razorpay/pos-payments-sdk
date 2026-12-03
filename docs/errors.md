# Error codes

Every failed call returns the response envelope with `status` set to `fail` and an `error` object:

```json
{
    "status": "fail",
    "error": {
        "code": "RZP_1000008",
        "message": "Expired Card / Invalid Expiration Date. Please use a valid card."
    }
}
```

Use the **code** to decide what your app does and show the **message** to the user. Do not match on message text: it can change.

| Prefix | Comes from | Section |
|---|---|---|
| `RZP_0000xxx` | The Razorpay POS server | [Server errors](#server-errors) |
| `RZP_1000xxx` | The payment gateway or bank, passed on by the server | [PG errors](#pg-errors) |
| `RZPCLI_3230xx` | The SDK itself | [SDK errors](#sdk-errors) |

From SDK 4.01 server codes start with `RZP_` and SDK codes with `RZPCLI_`. Earlier SDK versions returned the same codes as `EZETAP_…` and `EZECLI_…` (and `ERROR_323024`), with the same digits: `RZP_1000008` is the former `EZETAP_1000008` and `RZPCLI_323049` the former `EZECLI_323049`. Razorpay POS logs and support may still quote the former form. See [Naming](naming.md).

Messages that contain `{0}` or `{1}` have the values filled in at run time. The messages below are the documented wording, with the product name written as Razorpay POS. The server may word a message differently.

How to react to the failures is explained in [Handling failures](guides/handling-failures.md).

## Common errors

These are the most typical errors during transactions.

| Code | Message |
|---|---|
| `RZP_1000003` | Card Declined. Please try again. If the problem persists, please try another card or contact card issuer. The bank that has issued this card has DECLINED the transaction and has not approved the transaction. |
| `RZP_1000013` | Invalid PIN. Please try again. |
| `RZP_1000001` | Payment Failed. Please try again. If the problem persists, please try another card or contact card issuer. |
| `RZP_0000130` | Operation Failed. New Keys are required by the device. Please prepare the device and try again. |
| `RZP_0000089` | Processing Failed. We were unable to get information from card. Please try again. If the problem persists, try a different card or call Razorpay POS Support. |
| `RZP_1000008` | Expired Card / Invalid Expiration Date. Please use a valid card. |

`RZP_0000089` and `RZP_0000130` appear here and in the server errors with different wording. They are the same codes.

## Server errors

The message against each code describes the event and the action to take.

| Code | Message |
|---|---|
| `RZP_0000000` | An error occurred while processing the request on Razorpay POS. Please try again. |
| `RZP_0000001` | An error occurred while connecting to Razorpay POS payment platform. Please try again. |
| `RZP_0000002` | API version is invalid. SESSION_EXPIRED Your session has expired. Please login again. |
| `RZP_0000003` | Your session has expired. Please login again. |
| `RZP_0000004` | User cannot perform this operation. |
| `RZP_0000005` | This is an unsupported operation. |
| `RZP_0000006` | Invalid email address detected. Please enter a valid email address. |
| `RZP_0000007` | Name must be more than 3 characters and can containing letters, hyphen, period and space. |
| `RZP_0000008` | Username must be more than 3 characters containing letters and numbers. Recommended to use your mobile number. |
| `RZP_0000009` | Password is too short. |
| `RZP_0000010` | Mobile number should have less than 13 digits. You entered {0}. |
| `RZP_0000011` | App not found with Id: {0} and version code: {1} |
| `RZP_0000012` | Bad swipe detected. Please make sure that the Razorpay POS Device is connected properly and try again. |
| `RZP_0000013` | Razorpay POS Device cannot be used because it is already registered to another merchant. Please contact Razorpay POS Customer Support. |
| `RZP_0000014` | Razorpay POS Device has been deactivated. Please contact Razorpay POS Customer Support. |
| `RZP_0000015` | Unexpected Serial Length: {0}. Please try again. |
| `RZP_0000016` | Razorpay POS Device is already registered with a different serial. |
| `RZP_0000017` | Razorpay POS Device Registration or Activation Failed. Please try again. |
| `RZP_0000018` | Razorpay POS Device could not be identified. Please make sure that the Razorpay POS Device is connected properly and try again. |
| `RZP_0000019` | You cannot use this Razorpay POS Device. |
| `RZP_0000020` | Another Razorpay POS Device exists with the Serial No: {0}. |
| `RZP_0000021` | Cannot assign a Terminal to Razorpay POS Device. |
| `RZP_0000022` | A device couldn't not be determined. Either session expired or device doesn't exist. Please register the Razorpay POS Device and enter Serial No. again. |
| `RZP_0000023` | Invalid Licence Label: {0} |
| `RZP_0000024` | Signature already captured for {0} |
| `RZP_0000025` | Invalid Transaction ID: {0}. |
| `RZP_0000026` | Transaction not found {0} |
| `RZP_0000027` | Transaction cannot be voided in its current status. |
| `RZP_0000028` | Did not find transactionId: {0} for automatic void. |
| `RZP_0000029` | Transaction is not authorized. |
| `RZP_0000030` | Processing failed. A Terminal could not be identified for {0} card. Please try a different card. |
| `RZP_0000031` | Processing failed. Please try again. |
| `RZP_0000032` | Processing Failed. Unable to get response from Razorpay POS payment platform. Please try again. |
| `RZP_0000033` | You have already made a similar payment for the same Ref# {0} for the same amount {1}. Please check the status of the payment(s) made before you proceed. |
| `RZP_0000034` | Processing failed. Please try again. |
| `RZP_0000035` | Refund already processed. |
| `RZP_0000036` | Tip already processed. |
| `RZP_0000037` | Reference number has unsupported characters {0}. Please try again. |
| `RZP_0000038` | Amount more than original. |
| `RZP_0000039` | Amount is invalid. |
| `RZP_0000040` | Card swiped in pre auth and confirm/release order is not the same. |
| `RZP_0000041` | Processing failed. Please try again. |
| `RZP_0000042` | Card requires PIN and is not supported currently. Please use any Visa or MasterCard that does not require a PIN. |
| `RZP_0000043` | Automatic void failed. |
| `RZP_0000044` | Please enter card's last 4 digits and try again. |
| `RZP_0000045` | The last 4 digits entered by the user don't match card's last 4 digits. |
| `RZP_0000046` | Tip cannot be processed for this Transaction. |
| `RZP_0000047` | Tip amount is greater than allowed. |
| `RZP_0000048` | Tip is not enabled for this merchant. |
| `RZP_0000049` | Invalid Tip Amount. |
| `RZP_0000050` | Transaction amount is greater than the allowed limit. |
| `RZP_0000051` | Limit for number of transactions allowed per day has been reached. |
| `RZP_0000052` | Limit for total transaction amount for the day has been reached. |
| `RZP_0000053` | No process data found |
| `RZP_0000054` | The specified process code does not exist for the merchant. Please contact Razorpay POS Support. |
| `RZP_0000055` | Specified data could not be deleted. Please contact support. |
| `RZP_0000056` | Terminals not configured for merchant. |
| `RZP_0000057` | An active Terminal could not be found. Please try again. |
| `RZP_0000058` | Terminal could not be found for ID: {0} |
| `RZP_0000059` | Payment Failed. All terminals are busy. Please try again after some time. |
| `RZP_0000060` | Terminal settlement failed for {0} |
| `RZP_0000061` | No transaction records found. |
| `RZP_0000062` | Transaction already signed {0} |
| `RZP_0000063` | Change password failed: {0} |
| `RZP_0000064` | Passwords entered should match. |
| `RZP_0000065` | Password has already been used before. |
| `RZP_0000066` | Password too short. |
| `RZP_0000067` | Password has repeating characters. |
| `RZP_0000068` | Password has sequences like 123. |
| `RZP_0000069` | Password has invalid characters. |
| `RZP_0000070` | Minimum alphanumeric and numeric characters not found. |
| `RZP_0000071` | Password has been used before. |
| `RZP_0000072` | Password not changed. Please try again. |
| `RZP_0000073` | Invalid credentials. Verify your credentials, login again, or contact your supervisor. |
| `RZP_0000074` | Switch Exception thrown. Settlement Failed. |
| `RZP_0000075` | Message cannot be saved without a code. |
| `RZP_0000076` | Payment Succeeded. Data Update Failed. |
| `RZP_0000077` | Receipt could not be sent. |
| `RZP_0000078` | Message not found with code {0}. |
| `RZP_0000079` | Razorpay POS payment platform received an unauthenticated request. |
| `RZP_0000080` | Terminal was busy processing last transaction. Please try again. |
| `RZP_0000081` | Payment Failed. We are still processing last request from the Razorpay POS Device. Payment gateways can take up to 2 minutes to respond. Please try again later. |
| `RZP_0000082` | Payment Failed. Please try again. |
| `RZP_0000083` | The transaction is being updated by another request. Please try again after some time. |
| `RZP_0000084` | You have attempted a similar payment for the same amount {0} using the same card within {1}. Please check the status of the payment(s) made before you proceed. To make another payment with the same card, try after {1}. |
| `RZP_0000085` | You can not create messages. Please contact system administrator. |
| `RZP_0000086` | This message can not be changed or overridden. |
| `RZP_0000087` | Card Declined. Merchant does not support cards starting with {0}. Please try a different Debit card. |
| `RZP_0000088` | Razorpay POS Device has not been registered. Please register the device. |
| `RZP_0000089` | Unable to get information from card. Please make sure that the Razorpay POS Device is connected properly and try again. |
| `RZP_0000090` | Signature is not required for a failed transaction. |
| `RZP_0000091` | Unsupported payment gateway for this request. |
| `RZP_0000092` | Terminal Settlement Failed. |
| `RZP_0000093` | Terminal not configured properly. Please contact Razorpay POS Support. |
| `RZP_0000094` | No such catalog was found, please check the catalog code. |
| `RZP_0000095` | Error parsing JSON request. |
| `RZP_0000096` | Catalog with this code already exists. |
| `RZP_0000097` | Amount has to be in INR. |
| `RZP_0000098` | {0} Error : External server responded with failure message - {1} |
| `RZP_0000099` | Error in configuration of Razorpay POS adapter. Please contact Razorpay POS support |
| `RZP_0000100` | Invalid response from merchant server. Please contact Razorpay POS support. |
| `RZP_0000101` | Integration Error. |
| `RZP_0000102` | Catalog is not enabled for the merchant |
| `RZP_0000103` | {0} Error : Catalog could not be retrieved from the remote server |
| `RZP_0000104` | {0} Error : Unable to establish connection with server |
| `RZP_0000105` | Processing Failed. Refund is not allowed for EMI transactions. |
| `RZP_0000106` | EMI Term missing from setup. |
| `RZP_0000107` | Issuer code is invalid or missing from setup. |
| `RZP_0000108` | Merchant acquisition not setup. |
| `RZP_0000109` | Acquirer code is invalid or missing from setup. |
| `RZP_0000110` | Invalid EMI selected. Please try a valid EMI option. |
| `RZP_0000111` | Processing Failed. Amount entered is less than minimum required by the EMI option selected. |
| `RZP_0000112` | Processing Failed. We could not find a terminal for the EMI selected. Please contact Razorpay POS Support. |
| `RZP_0000113` | Processing Failed. Card issuing bank doesn't support EMI payments with this card. Please choose a different option to pay or make a full payment. |
| `RZP_0000114` | Processing Failed. EMI is not supported by the merchant. |
| `RZP_0000115` | Processing Failed. The selected EMI option is inactive. |
| `RZP_0000116` | File Upload Failed. Please make sure the size of the file does not exceed 1 MB. |
| `RZP_0000117` | You have a pending Pre auth in the system. Please confirm that pre auth first and then try again. |
| `RZP_0000118` | Amex card is not supported for payment, please use VISA/Master Card. |
| `RZP_0000119` | Invalid Value for maximum refund allowed: {0}. Please enter a value greater than -100. |
| `RZP_0000120` | Processing Failed. Refund is not allowed for the merchant. |
| `RZP_0000121` | Processing Failed. Amount can not be more than refundable amount. Original Amount: {0} Amount To Refund: {1} Refundable Amount: {2} |
| `RZP_0000122` | Processing Failed. Transaction can not be refunded in its current status. |
| `RZP_0000123` | Operation Failed. Multiple Devices found with the serial selected. |
| `RZP_0000124` | Operation Failed. Labels need to be configured. Please contact Razorpay POS Support. |
| `RZP_0000125` | Operation Failed. A terminal matching the given selection could not be found. Please contact Razorpay POS Support. |
| `RZP_0000126` | Reversal Failed. Payment reversal is pending. |
| `RZP_0000127` | Process Data not saved. ref missing for item no. {0} |
| `RZP_0000128` | Process Data save failed for item no. {0}. Items before this entry could have been saved. Reason: {1} |
| `RZP_0000129` | Please specify process code. If you are not aware of it, please contact Razorpay POS Support. |
| `RZP_0000130` | Operation Failed. New Keys are required by the device. Please pair the device and try again. |
| `RZP_0000131` | Processing Failed. Please pair the device and try again. |
| `RZP_0000132` | Processing Failed. Random number not found. Please try again. |
| `RZP_0000133` | Pin is required for this transaction. |
| `RZP_0000134` | Pairing Failed. Please try again. |
| `RZP_0000135` | Pairing failed while trying to exchange keys. Please try again. |
| `RZP_0000136` | Pairing Failed. Terminals used by Device need to be settled. Please contact Razorpay POS Support. |
| `RZP_0000137` | Unable to download Razorpay POS Service Application. Please contact Razorpay POS Support. |
| `RZP_0000138` | Chip Card declined transaction. |
| `RZP_0000139` | Failed! You need to upgrade to the new Razorpay POS Chip & PIN enabled device. Please contact Razorpay POS Support. |
| `RZP_0000140` | Incorrect old password. |
| `RZP_0000141` | Failed to find a terminal for device used. Please contact Razorpay POS Support. |
| `RZP_0000142` | Device Serial has already been registered with a different Device ID. Please contact Razorpay POS Support. |
| `RZP_0000143` | Cache Refresh Failed. |
| `RZP_0000144` | Txn can not be reversed in its current status. |
| `RZP_0000145` | Txn can not be confirmed in its current status. |
| `RZP_0000146` | Merchant Acquisition record not found. |
| `RZP_0000147` | Merchant Acquisition already exists with this combination. |
| `RZP_0000148` | Invalid Org Code. |
| `RZP_0000149` | Razorpay POS Servers are initializing. Please try after some time. |
| `RZP_0000150` | Processing Failed. Could not connect to Razorpay POS Payment Platform. Please try after some time. |
| `RZP_0000151` | Processing Failed. Invalid terminal passed. Please contact Razorpay POS Support. |
| `RZP_0000152` | Processing Failed. Terminal selected not available for merchant. |
| `RZP_0000153` | Processing Failed. Amount entered is less than minimum required by the terminal. |
| `RZP_0000154` | Processing Failed. Terminal is inactive. Please contact Razorpay POS Support. |
| `RZP_0000155` | Processing Failed. Both EMI and Terminal options can't be selected. Please select only one. |
| `RZP_0000156` | Card Not Supported. |
| `RZP_0000157` | Void not allowed For this transaction. |
| `RZP_0000158` | Cash Back amount has to be greater than 0. |
| `RZP_0000159` | Process Data information is missing. Please contact Razorpay POS Support. |
| `RZP_0000160` | Txn Processing Failed. |
| `RZP_0000161` | Recurring Process Data not found. Please contact Razorpay POS Support. |
| `RZP_0000162` | Transaction amount is less than the allowed limit. |
| `RZP_0000163` | Cash Back amount greater than configured. |
| `RZP_0000164` | Processing Failed. Amount entered is more than maximum allowed for the terminal. |
| `RZP_0000165` | Change not allowed as some terminals are not settled. Please settle terminals before making changes. |
| `RZP_0000166` | Cash Back not allowed. |
| `RZP_0000167` | This transaction is not allowed without PIN. Please enter PIN and try again. |
| `RZP_0000168` | Cash Payment is not enabled for the merchant. Please contact Razorpay POS Support. |
| `RZP_0000169` | Cheque Payment is not enabled for the merchant. Please contact Razorpay POS Support. |
| `RZP_0000170` | Bank Code, Cheque No. and Cheque Date are mandatory for cheque payment. |
| `RZP_0000171` | Invalid Date format for Cheque Date. Please pass cheque date in yyyy-MM-dd format. |
| `RZP_0000172` | Invalid File. Please check whether file format is different from what is expected. |
| `RZP_0000173` | Invalid no. of headers. Please make sure no. of headers are more than {0} and less than {1}. |
| `RZP_0000174` | No. of headers and descriptions don't match. |
| `RZP_0000175` | Duplicate headers found: {0} |
| `RZP_0000176` | Invalid Start Date: {0} |
| `RZP_0000177` | Invalid End Date: {0} |
| `RZP_0000178` | End date occurs before start date. |
| `RZP_0000179` | Invalid Frequency: {0} |
| `RZP_0000180` | Invalid Frequency Interval: {0} |
| `RZP_0000181` | Data Received from device serial {0}. Txn will fail. |
| `RZP_0000182` | NO DATA RECEIVED FROM DEVICE SERIAL {0}. Txn will fail. |

## PG errors

Error codes that a payment gateway may return while it processes a payment request.

| Code | Message |
|---|---|
| `RZP_1000000` | Transaction Approved. |
| `RZP_1000001` | Payment Failed. Please try again. If the problem persists, please try another card or contact card issuer. |
| `RZP_1000002` | Payment Failed. Please try again. If the problem persists, please contact Razorpay POS Support. |
| `RZP_1000003` | Card Declined. Please try again. If the problem persists, please try another card or contact card issuer. |
| `RZP_1000004` | Payment Failed. Please verify ID and signature of the card holder. |
| `RZP_1000005` | Payment Failed. Please try again. |
| `RZP_1000006` | Partially Approved. |
| `RZP_1000007` | Invalid Amount. Please verify amount and try again. |
| `RZP_1000008` | Expired Card / Invalid Expiration Date. Please use a valid card. |
| `RZP_1000009` | Card Declined. This card can not be used due to security reasons. Please use another card. |
| `RZP_1000010` | Exceeded PIN attempts. Please try another card. |
| `RZP_1000011` | Invalid Checking Account. Please try another card or contact card issuer. |
| `RZP_1000012` | Invalid Savings Account. Please try another card or contact card issuer. |
| `RZP_1000013` | Invalid PIN. Please try again. |
| `RZP_1000014` | Amount Exceeds Card Limit. Please use a card with higher limit. |
| `RZP_1000015` | Card Use Limit Exceeded. Please use another card. |
| `RZP_1000016` | Settlement Failed. Batch already open. |
| `RZP_1000017` | Settlement Failed. Bad batch number. |
| `RZP_1000018` | Key Exchange Failure. |
| `RZP_1000019` | Invalid Currency. Please use INR. |
| `RZP_1000020` | Payment Failed. Card does not have enough points. |
| `RZP_1000021` | Payment Failed. Please try after some time. |
| `RZP_1000022` | Payment Failed. Please try after 5 minutes. |
| `RZP_1000023` | Settlement Failed. Total does not match. |
| `RZP_1000024` | Settlement Failed. Transaction not found. |
| `RZP_1000025` | Settlement Failed. Batch not found. |
| `RZP_1000026` | Approved. Ask customer to call card issuer. |
| `RZP_1000027` | Transaction Failed. Terminal not configured. Please contact Razorpay POS Support. |
| `RZP_1000028` | Invalid Merchant Setup. Please contact Razorpay POS Support. |
| `RZP_1000029` | Invalid Credit Account. Please contact card issuer. |
| `RZP_1000030` | Invalid Account. Please contact card issuer. |
| `RZP_1000031` | Insufficient Funds. Please use another card. |
| `RZP_1000032` | Cash Limit Exceeded. Please use another card. |
| `RZP_1000033` | International Card Not Accepted. Please try another card. |

## SDK errors

Error codes returned by the SDK itself. The table is the list in SDK 4.01.

| Code | Message | Raised when |
|---|---|---|
| `RZPCLI_323000` | Looks like you have not defined EzeAPIActivity in your Manifest file. | `EzeAPIActivity` is missing from the merged manifest. |
| `RZPCLI_323001` | Something went wrong while calling Marshmallow permission API. Please make sure you add Google support library to your project. | Not returned since 4.01: the SDK no longer installs the POS App. Kept for source compatibility. |
| `RZPCLI_323002` | Failed to install the service app, Please try again later. | Not returned since 4.01: the SDK no longer installs the POS App. Kept for source compatibility. |
| `RZPCLI_323003` | Service app installation was cancelled | The POS App is not installed and the user tapped **Cancel** in the SDK's dialog that offers to open Google Play. See [`playStoreHosting`](initialize.md#playstorehosting). |
| `RZPCLI_323004` | Service app installation failed | Not returned since 4.01: the SDK no longer installs the POS App. Kept for source compatibility. |
| `RZPCLI_323005` | Service app installation was aborted | Not returned since 4.01: the SDK no longer installs the POS App. Kept for source compatibility. |
| `RZPCLI_323006` | Device not initialized, call INITIALIZE API. | Another API was called before `initialize`. |
| `RZPCLI_323007` | Mandatory parameters are missing | A mandatory request field is missing or empty. |
| `RZPCLI_323008` | Error occurred during Initialize device |  |
| `RZPCLI_323009` | Error occurred during TAKE PAYMENT |  |
| `RZPCLI_323010` | Error occurred in Transaction History |  |
| `RZPCLI_323011` | Error occurred in get Transaction Detail |  |
| `RZPCLI_323012` | Error occurred in ATTACH SIGNATURE |  |
| `RZPCLI_323013` | Error occurred in VOID TRANSACTION |  |
| `RZPCLI_323014` | Error occurred in LOGOUT |  |
| `RZPCLI_323015` | Error occurred during update | Not returned since 4.01: the update check was removed. Kept for source compatibility. |
| `RZPCLI_323016` | Please fill the amount |  |
| `RZPCLI_323017` | Error occurred while checking for incomplete transactions |  |
| `RZPCLI_323018` | Error occurred in PRINT RECEIPT |  |
| `RZPCLI_323019` | Error occurred in PRINT BITMAP |  |
| `RZPCLI_323020` | User denied permission to access storage. Service App could not be downloaded | Not returned since 4.01: the SDK no longer installs the POS App. Kept for source compatibility. |
| `RZPCLI_323021` | Storage permission denied by user. Goto Settings -> Apps -> Select your application -> Permissions -> Enable Storage | Not returned since 4.01: the SDK no longer installs the POS App. Kept for source compatibility. |
| `RZPCLI_323022` | Error occurred in Reset Password |  |
| `RZPCLI_323023` | Prepare Device is not supported in initialize device for custom login |  |
| `RZPCLI_323024` | Email is invalid |  |
| `RZPCLI_323025` | Error occurred in Initiate Receipt Send API. |  |
| `RZPCLI_323026` | Please fill the mobile number |  |
| `RZPCLI_323027` | Please fill the transaction id |  |
| `RZPCLI_323028` | Error occurred in STOP PAYMENT |  |
| `RZPCLI_323029` | Failed to install the app since permission denied by the user. | Not returned since 4.01: the SDK no longer installs the POS App. Kept for source compatibility. |
| `RZPCLI_323030` | Error occurred in updating user setting. |  |
| `RZPCLI_323031` | Error occurred in get device info. |  |
| `RZPCLI_323031` | Error occurred in get soundbox device info. |  |
| `RZPCLI_323032` | API is missing, upgrade SDK or contact Razorpay support |  |
| `RZPCLI_323033` | Error occurred in subscribe to topic. |  |
| `RZPCLI_323033` | Error occurred in scanning barcode |  |
| `RZPCLI_323034` | Error occurred in unSubscribe to topic. |  |
| `RZPCLI_323035` | Error occurred in acknowledge to topic. |  |
| `RZPCLI_323036` | Error occurred in get card info. |  |
| `RZPCLI_323037` | Error occurred during payment. Call get transaction detail | A payment was started but the result could not be read or is not `AUTHORIZED`: look the payment up before retrying. |
| `RZPCLI_323038` | Error occurred in loading balance |  |
| `RZPCLI_323039` | Error occurred in getting login response |  |
| `RZPCLI_323040` | Error occurred in service request |  |
| `RZPCLI_323041` | Not able to find the valid action to continue. |  |
| `RZPCLI_323042` | Error occurred while mapping DQR device serial |  |
| `RZPCLI_323043` | Something went wrong |  |
| `RZPCLI_323043` | Error occurred while printing Chargeslips |  |
| `RZPCLI_323043` | Error occurred while updating session |  |
| `RZPCLI_323044` | Cookie is Empty | `updateSession` was called without a session cookie. |
| `RZPCLI_323045` | Last Session updated time is Empty | `updateSession` was called without the last session update time. |
| `RZPCLI_323046` | Result data is Empty |  |
| `RZPCLI_323047` | Error occurred while initiating service |  |
| `RZPCLI_323048` | Error occurred while battery optimization |  |
| `RZPCLI_323049` | Razorpay POS App is not installed on this device | The POS App is not installed on the device. Install it, then call again. See [`playStoreHosting`](initialize.md#playstorehosting). |

Notes on this table:

- `RZPCLI_323033` is used for two different errors, "Error occurred in subscribe to topic." and "Error occurred in scanning barcode". Both are in SDK 4.01. `RZPCLI_323031` and `RZPCLI_323043` are also used for more than one error.
- Most of these codes can only happen because of a setup or input problem. See [Handling failures](guides/handling-failures.md#1-input-validation-failures).
