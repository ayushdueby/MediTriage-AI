import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.meditriage.ai',
  appName: 'MediTriage AI',
  webDir: 'dist',
  server: {
    androidScheme: 'https',
    // For local dev with physical device on same network, set your machine's LAN IP:
    // url: 'http://192.168.x.x:5173',
    // cleartext: true,
  },
  android: {
    allowMixedContent: false,
    backgroundColor: '#1e3a8a',
  },
  plugins: {
    SplashScreen: {
      launchShowDuration: 2000,
      backgroundColor: '#1e3a8a',
      androidSplashResourceName: 'splash',
      showSpinner: false,
    },
    StatusBar: {
      style: 'LIGHT',
      backgroundColor: '#1e3a8a',
    },
  },
};

export default config;
