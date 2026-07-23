import React, { useState } from 'react';
import { useAuth } from '../firebase';

function AuthScreen() {
  const [isSignUpMode, setIsSignUpMode] = useState(false);
  const [isCustomer, setIsCustomer] = useState(true);
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const { login, signup } = useAuth();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      if (isSignUpMode) {
        if (password !== confirmPassword) {
          throw new Error("Passwords do not match.");
        }
        if (password.length < 6) {
          throw new Error("Password must be at least 6 characters.");
        }
        await signup(fullName, email, password, isCustomer);
      } else {
        await login(email, password);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex flex-col items-center justify-center min-h-screen p-6" style={{ backgroundColor: 'var(--local-boost-bg)' }}>
      <div className="w-full max-w-md bg-white rounded-xl shadow-lg p-8">
        <div className="text-center mb-8">
          <h1 className="text-4xl font-black mb-2">
            <span style={{ color: 'black' }}>Local</span>
            <span style={{ color: 'var(--local-boost-orange)' }}>|</span>
            <span style={{ color: 'black' }}>Boost</span>
          </h1>
          <p className="text-gray text-sm">
            {isSignUpMode ? "Create a new account" : "Sign in to your account"}
          </p>
        </div>

        {isSignUpMode && (
          <div className="flex w-full h-12 border border-gray-200 rounded-lg p-1 mb-6">
            <button
              type="button"
              className={`flex-1 rounded-md font-bold transition-colors ${isCustomer ? 'bg-orange text-white' : 'text-gray bg-transparent'}`}
              onClick={() => setIsCustomer(true)}
            >
              Customer
            </button>
            <button
              type="button"
              className={`flex-1 rounded-md font-bold transition-colors ${!isCustomer ? 'bg-orange text-white' : 'text-gray bg-transparent'}`}
              onClick={() => setIsCustomer(false)}
            >
              Business Owner
            </button>
          </div>
        )}

        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          {isSignUpMode && (
            <div>
              <label className="input-label">FULL NAME</label>
              <input
                className="input-field"
                type="text"
                placeholder="Arjun Kumar"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />
            </div>
          )}

          <div>
            <label className="input-label">EMAIL</label>
            <input
              className="input-field"
              type="email"
              placeholder="arjun@email.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div>
            <label className="input-label">PASSWORD</label>
            <input
              className="input-field"
              type="password"
              placeholder={isSignUpMode ? "Create a strong password" : "Enter password"}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          {isSignUpMode && (
            <div>
              <label className="input-label">CONFIRM PASSWORD</label>
              <input
                className="input-field"
                type="password"
                placeholder="Repeat password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                required
              />
            </div>
          )}

          {error && <p className="text-red-500 text-sm mt-2" style={{ color: 'red' }}>{error}</p>}

          <button
            type="submit"
            disabled={loading}
            className="btn-primary mt-4"
          >
            {loading ? "Please wait..." : (isSignUpMode ? "Create Account →" : "Sign In →")}
          </button>
        </form>

        <div className="mt-8 text-center text-sm text-gray">
          {isSignUpMode ? "Already have an account? " : "Don't have an account? "}
          <button
            type="button"
            className="text-primary font-bold hover:underline bg-transparent border-none"
            onClick={() => {
              setIsSignUpMode(!isSignUpMode);
              setError("");
            }}
          >
            {isSignUpMode ? "Sign In" : "Sign Up"}
          </button>
        </div>
      </div>
    </div>
  );
}

export default AuthScreen;
