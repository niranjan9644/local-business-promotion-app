import { initializeApp } from "firebase/app";
import { getAuth, signInWithEmailAndPassword, createUserWithEmailAndPassword, signOut, onAuthStateChanged } from "firebase/auth";
import { getFirestore, doc, setDoc, getDoc, collection, onSnapshot, collectionGroup } from "firebase/firestore";
import { useState, useEffect } from 'react';

// Replaced with actual Firebase project configuration
const firebaseConfig = {
  apiKey: "AIzaSyDiyElgsajUXtPHnLL3k6V7Qjvd5QdStu4",
  authDomain: "localbusinesspromotionapp.firebaseapp.com",
  projectId: "localbusinesspromotionapp",
  storageBucket: "localbusinesspromotionapp.firebasestorage.app",
  messagingSenderId: "759104636338",
  appId: "1:759104636338:web:d153ca72a870e8353390ab",
  measurementId: "G-3TMPPNT2GV"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const db = getFirestore(app);

// Authentication Hook
export function useAuth() {
  const [currentUser, setCurrentUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [role, setRole] = useState(null);

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, async (user) => {
      setCurrentUser(user);
      if (user) {
        // Fetch role
        const businessDoc = await getDoc(doc(db, "businesses", user.uid));
        if (businessDoc.exists()) {
          setRole("business");
        } else {
          setRole("customer");
        }
      } else {
        setRole(null);
      }
      setLoading(false);
    });

    return unsubscribe;
  }, []);

  const login = (email, password) => {
    return signInWithEmailAndPassword(auth, email, password);
  };

  const signup = async (fullName, email, password, isCustomer) => {
    const result = await createUserWithEmailAndPassword(auth, email, password);
    const uid = result.user.uid;
    
    const collectionName = isCustomer ? "users" : "businesses";
    await setDoc(doc(db, collectionName, uid), {
      name: fullName,
      email: email,
      role: isCustomer ? "consumer" : "business_owner"
    });
    return result;
  };

  const logout = () => {
    return signOut(auth);
  };

  return {
    currentUser,
    role,
    login,
    signup,
    logout,
    loading
  };
}
