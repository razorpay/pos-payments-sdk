import React, {useState} from 'react';
import {
  Alert,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
} from 'react-native';
import RNRazorpayPosSdk from 'react-native-razorpay-pos-sdk';

// Defined outside HomeScreen on purpose: components created inside a render function are
// re-mounted on every keystroke and would drop the keyboard focus.
const Field = ({placeholder, onChangeText, value}) => (
  <TextInput
    style={styles.input}
    placeholder={placeholder}
    placeholderTextColor="#fff"
    value={value}
    onChangeText={onChangeText}
  />
);

const Button = ({label, onPress}) => (
  <TouchableOpacity style={styles.button} onPress={onPress}>
    <Text style={styles.buttonText}>{label}</Text>
  </TouchableOpacity>
);

// Every SDK operation of the plugin, one button each. Requests are JSON strings
// (JSON.stringify), responses are JSON strings {status, result, error}.
const HomeScreen = ({userName, onClosed}) => {
  const [customerName, setCustomerName] = useState('');
  const [amount, setAmount] = useState('');
  const [mobile, setMobile] = useState('');
  const [email, setEmail] = useState('');
  const [agentName, setAgentName] = useState(userName);
  const [referenceId, setReferenceId] = useState('');
  const [txnId, setTxnId] = useState('');

  // Calls RNRazorpayPosSdk[method](request) and shows the outcome. Methods without a request
  // (prepareDevice, printBitmap, close) are called with no argument.
  const call = async (method, request) => {
    try {
      const args = request === undefined ? [] : [request];
      const response = JSON.parse(await RNRazorpayPosSdk[method](...args));
      if (response.status === 'success') {
        const text = JSON.stringify(response.result, null, 2) || 'OK';
        Alert.alert(method, text.slice(0, 1000));
        return response;
      }
      Alert.alert(method, response.error.message);
    } catch (e) {
      Alert.alert(method, String(e.message || e));
    }
    return null;
  };

  // Returns a button handler that calls the SDK only when every named field is filled in.
  const whenFilled = (fields, action) => () => {
    const missing = Object.keys(fields).filter((label) => !fields[label]);
    if (missing.length > 0) {
      Alert.alert('Required', missing.join(', '));
      return;
    }
    action();
  };

  const paymentRequest = JSON.stringify({
    userName,
    amount,
    options: {
      references: {reference2: ' ', reference3: ' '},
      customer: {name: customerName, email: ''},
      amountTip: '0',
    },
  });

  // YYYY-MM-DD, as the SDK expects, in the device's local time
  const today = () => {
    const d = new Date();
    const pad = n => (n < 10 ? '0' + n : String(n));
    return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
  };

  const logout = async () => {
    const response = await call('close');
    if (response) {
      onClosed();
    }
  };

  const payment = (label, method) => (
    <Button
      label={label}
      onPress={whenFilled({Amount: amount, 'Customer name': customerName}, () =>
        call(method, paymentRequest),
      )}
    />
  );

  return (
    <ScrollView
      keyboardShouldPersistTaps="handled"
      contentContainerStyle={styles.body}>
      <Field placeholder="Customer name" onChangeText={setCustomerName} />
      <Field placeholder="Amount" onChangeText={setAmount} />
      {payment('PAY', 'pay')}
      {payment('BRAND EMI TRANSACTION', 'brandEMITransaction')}
      {payment('NORMAL EMI TRANSACTION', 'normalEMITransaction')}
      {payment('PRE AUTH', 'preAuth')}

      <Text style={styles.heading}>Device</Text>
      <Button label="PREPARE DEVICE" onPress={() => call('prepareDevice')} />
      <Button label="PRINT BITMAP (screenshot)" onPress={() => call('printBitmap')} />
      <Button
        label="CHECK INCOMPLETE TRANSACTION"
        onPress={() => call('checkForIncompleteTransaction', null)}
      />

      <Text style={styles.heading}>Receipt and support</Text>
      <Field placeholder="Mobile" onChangeText={setMobile} />
      <Field placeholder="Email" onChangeText={setEmail} />
      <Field placeholder="Transaction id" onChangeText={setTxnId} />
      <Button
        label="SEND RECEIPT"
        onPress={whenFilled({Mobile: mobile, Email: email, 'Transaction id': txnId}, () =>
          call(
            'sendReceipt',
            JSON.stringify({customerName, mobileNo: mobile, email, txnId}),
          ),
        )}
      />
      <Button
        label="PRINT RECEIPT"
        onPress={whenFilled({'Transaction id': txnId}, () => call('printReceipt', txnId))}
      />
      <Button
        label="SERVICE REQUEST"
        onPress={() =>
          call(
            'serviceRequest',
            JSON.stringify({
              merchant_phone_number: mobile,
              merchant_email: email,
              issueType: 'Connectivity Issue',
              tags: ['Connectivity Issue'],
              issueInfo: 'Sample service request',
            }),
          )
        }
      />

      <Text style={styles.heading}>Transactions</Text>
      <Field placeholder="Agent name" value={agentName} onChangeText={setAgentName} />
      <Button
        label="SEARCH TRANSACTION (today)"
        onPress={whenFilled({'Agent name': agentName}, () =>
          call(
            'searchTransaction',
            JSON.stringify({
              agentName,
              startDate: today(),
              endDate: today(),
              saveLocally: true,
            }),
          ),
        )}
      />
      <Field placeholder="Reference id" onChangeText={setReferenceId} />
      <Button
        label="GET TRANSACTION"
        onPress={whenFilled({'Reference id': referenceId}, () =>
          call(
            'getTransaction',
            JSON.stringify({
              options: {references: {additionalReferences: [referenceId]}},
            }),
          ),
        )}
      />
      <Button
        label="VOID TRANSACTION"
        onPress={whenFilled({'Transaction id': txnId}, () => call('voidTransaction', txnId))}
      />
      <Button
        label="ATTACH SIGNATURE"
        onPress={whenFilled({'Transaction id': txnId}, () =>
          call('attachSignature', JSON.stringify({txnId})),
        )}
      />
      <Button
        label="CONFIRM PRE AUTH"
        onPress={whenFilled({Amount: amount, 'Transaction id': txnId}, () =>
          call('confirmPreAuth', JSON.stringify({txnId, amount})),
        )}
      />
      <Button
        label="RELEASE PRE AUTH"
        onPress={whenFilled({'Transaction id': txnId}, () =>
          call('releasePreAuth', JSON.stringify({txnId})),
        )}
      />
      <Button
        label="STOP PAYMENT (ids separated by commas)"
        onPress={whenFilled({'Transaction id': txnId}, () =>
          call(
            'stopPayment',
            JSON.stringify({txnIds: txnId.split(',').map((id) => id.trim())}),
          ),
        )}
      />

      <Button label="CLOSE SESSION (LOGOUT)" onPress={logout} />
    </ScrollView>
  );
};

export default HomeScreen;

const styles = StyleSheet.create({
  body: {
    flexGrow: 1,
    alignItems: 'center',
    paddingVertical: 20,
    backgroundColor: '#003f5c',
  },
  heading: {
    color: '#FFFFFF',
    fontWeight: 'bold',
    fontSize: 16,
    marginVertical: 14,
  },
  input: {
    width: '80%',
    height: 44,
    marginBottom: 12,
    paddingHorizontal: 20,
    color: 'white',
    backgroundColor: '#465881',
    borderRadius: 25,
  },
  button: {
    width: '80%',
    height: 40,
    marginBottom: 12,
    borderRadius: 25,
    backgroundColor: '#fb5b5a',
    alignItems: 'center',
    justifyContent: 'center',
  },
  buttonText: {color: 'white', fontSize: 14},
});
