import React, {useState} from 'react';
import {
  ActivityIndicator,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
} from 'react-native';
import RNRazorpayPosSdk from 'react-native-razorpay-pos-sdk';

// Credentials are typed in at run time (kept in memory only), so nothing secret lives in the source.
const LoginScreen = ({onInitialized}) => {
  const [appKey, setAppKey] = useState('');
  const [merchantName, setMerchantName] = useState('');
  const [userName, setUserName] = useState('');
  const [appMode, setAppMode] = useState('DEMO');
  const [loading, setLoading] = useState(false);
  const [errorText, setErrorText] = useState('');

  const initialize = async () => {
    if (!appKey || !merchantName || !userName || !appMode) {
      setErrorText('All fields are required');
      return;
    }
    setErrorText('');
    setLoading(true);
    try {
      // The same key is sent as demoAppKey and prodAppKey (as the native sample does):
      // use a key that matches the app mode you enter.
      const request = JSON.stringify({
        userName,
        demoAppKey: appKey,
        prodAppKey: appKey,
        merchantName,
        appMode, // DEMO or PROD
        currencyCode: 'INR',
        captureSignature: false,
        prepareDevice: false,
      });
      const response = JSON.parse(await RNRazorpayPosSdk.initialize(request));
      if (response.status === 'success') {
        onInitialized(userName);
      } else {
        setErrorText(response.error.message);
      }
    } catch (e) {
      setErrorText(String(e.message || e));
    } finally {
      setLoading(false);
    }
  };

  return (
    <ScrollView
      keyboardShouldPersistTaps="handled"
      contentContainerStyle={styles.body}>
      <Text style={styles.title}>Razorpay POS SDK sample</Text>
      <TextInput
        style={styles.input}
        placeholder="App key"
        placeholderTextColor="#8b9cb5"
        autoCapitalize="none"
        autoCorrect={false}
        secureTextEntry={true}
        onChangeText={setAppKey}
      />
      <TextInput
        style={styles.input}
        placeholder="Merchant name"
        placeholderTextColor="#8b9cb5"
        autoCapitalize="none"
        onChangeText={setMerchantName}
      />
      <TextInput
        style={styles.input}
        placeholder="User name"
        placeholderTextColor="#8b9cb5"
        autoCapitalize="none"
        onChangeText={setUserName}
      />
      <TextInput
        style={styles.input}
        placeholder="App mode: DEMO or PROD"
        placeholderTextColor="#8b9cb5"
        autoCapitalize="characters"
        value={appMode}
        onChangeText={setAppMode}
      />
      {errorText !== '' && <Text style={styles.error}>{errorText}</Text>}
      {loading ? (
        <ActivityIndicator color="#FFFFFF" size="large" />
      ) : (
        <TouchableOpacity style={styles.button} onPress={initialize}>
          <Text style={styles.buttonText}>INITIALIZE</Text>
        </TouchableOpacity>
      )}
    </ScrollView>
  );
};

export default LoginScreen;

const styles = StyleSheet.create({
  body: {flexGrow: 1, justifyContent: 'center', backgroundColor: '#003f5c'},
  title: {
    color: '#FFFFFF',
    fontSize: 20,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 20,
  },
  input: {
    height: 44,
    marginHorizontal: 35,
    marginVertical: 8,
    paddingHorizontal: 15,
    color: 'white',
    borderWidth: 1,
    borderRadius: 30,
    borderColor: '#dadae8',
  },
  button: {
    backgroundColor: '#fb5b5a',
    height: 40,
    marginHorizontal: 35,
    marginVertical: 20,
    borderRadius: 30,
    alignItems: 'center',
  },
  buttonText: {color: '#FFFFFF', paddingVertical: 10, fontSize: 16},
  error: {color: 'red', textAlign: 'center', fontSize: 14},
});
