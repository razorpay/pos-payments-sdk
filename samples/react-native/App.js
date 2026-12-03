import React, {useState} from 'react';

import LoginScreen from './screens/LoginScreen';
import HomeScreen from './screens/HomeScreen';

// Two screens, no navigation library: Login (SDK initialize) -> Home (SDK operations).
const App = () => {
  const [userName, setUserName] = useState(null); // set after a successful initialize

  return userName === null ? (
    <LoginScreen onInitialized={setUserName} />
  ) : (
    <HomeScreen userName={userName} onClosed={() => setUserName(null)} />
  );
};

export default App;
