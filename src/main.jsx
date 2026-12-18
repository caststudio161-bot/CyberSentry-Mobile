import React from 'react'
import ReactDOM from 'react-dom/client'
import App from '@/App.jsx'
import '@/index.css'

// The app is a dark security dashboard — apply the dark token set at startup
// so auth pages (ForgotPassword, ResetPassword, etc.) render with dark tokens.
if (typeof document !== 'undefined') {
  document.documentElement.classList.add('dark');
}

ReactDOM.createRoot(document.getElementById('root')).render(
  <App />
)