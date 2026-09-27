// src/firebase/firebaseConfig.js
// Import the functions you need from the SDKs you need
import { initializeApp } from "firebase/app";
import { getAuth, GoogleAuthProvider } from "firebase/auth";

// Your web app's Firebase configuration
const firebaseConfig = {
  apiKey: "AIzaSyAu7ik1TpOZYHSFxvhLW5HeiGmZKwfcldc",
  authDomain: "asee-a2b35.firebaseapp.com",
  databaseURL: "https://asee-a2b35-default-rtdb.europe-west1.firebasedatabase.app",
  projectId: "asee-a2b35",
  storageBucket: "asee-a2b35.firebasestorage.app",
  messagingSenderId: "1023864809175",
  appId: "1:1023864809175:web:b29442a050249959e4b292",
  measurementId: "G-FTMT526K83"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);

// Exportamos la autenticación para que la use el frontend
export const auth = getAuth(app);
export const googleProvider = new GoogleAuthProvider();



