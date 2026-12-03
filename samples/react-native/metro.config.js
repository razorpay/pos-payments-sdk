/**
 * Metro configuration for React Native
 * https://github.com/facebook/react-native
 *
 * The POS SDK plugin lives outside this app (../../packages/react-native-razorpay-pos-sdk) and is
 * installed as a "file:" dependency, i.e. as a symlink. Metro does not follow symlinks by itself,
 * so the plugin folder is watched and resolved explicitly.
 *
 * @format
 */
const path = require('path');

const pluginRoot = path.resolve(__dirname, '../../packages/react-native-razorpay-pos-sdk');

module.exports = {
  watchFolders: [pluginRoot],
  resolver: {
    extraNodeModules: {
      'react-native-razorpay-pos-sdk': pluginRoot,
      // the plugin imports react-native; resolve it from this app, not from the plugin folder
      'react-native': path.resolve(__dirname, 'node_modules/react-native'),
    },
  },
  transformer: {
    getTransformOptions: async () => ({
      transform: {
        experimentalImportSupport: false,
        inlineRequires: false,
      },
    }),
  },
};
