import { Toaster } from "@/components/ui/toaster"
import { lazy, Suspense } from 'react'
import { QueryClientProvider } from '@tanstack/react-query'
import { queryClientInstance } from '@/lib/query-client'
import { BrowserRouter as Router, Route, Routes, Navigate } from 'react-router-dom';
import PageNotFound from './lib/PageNotFound';
import { AuthProvider, useAuth } from '@/lib/AuthContext';
import UserNotRegisteredError from '@/components/UserNotRegisteredError';
import ScrollToTop from './components/ScrollToTop';
import ProtectedRoute from '@/components/ProtectedRoute';
import { LanguageProvider } from '@/lib/LanguageContext';
import AppLayout from '@/components/AppLayout';
import DeviceLockGate from '@/components/DeviceLockGate';
// Auth pages
import Login from '@/pages/Login';
import Register from '@/pages/Register';
import ForgotPassword from '@/pages/ForgotPassword';
import ResetPassword from '@/pages/ResetPassword';
// App pages
import Welcome from '@/pages/Welcome';
import Dashboard from '@/pages/Dashboard';
import VPN from '@/pages/VPN';
import Antivirus from '@/pages/Antivirus';
import AntivirusDashboard from '@/pages/AntivirusDashboard';
import Mobile from '@/pages/Mobile';
import Profile from '@/pages/Profile';
import Settings from '@/pages/Settings';
import Contact from '@/pages/Contact';
import LockScreen from '@/pages/LockScreen';
import Family from '@/pages/Family';
import ParentDashboard from '@/pages/ParentDashboard';
import AppLockout from '@/pages/AppLockout';
import SyncPower from '@/pages/SyncPower';
import SecondLine from '@/pages/SecondLine';
import Telecom from '@/pages/Telecom';
import WebShop from '@/pages/WebShop';
import CyberSentryMarket from '@/pages/CyberSentryMarket';
import Orders from '@/pages/Orders';
import Diagnostics from '@/pages/Diagnostics';
import Assistant from '@/pages/Assistant';
import ProtectedLock from '@/pages/ProtectedLock';
import ManagementDashboard from '@/pages/ManagementDashboard';
import HomeNetwork from '@/pages/HomeNetwork';
import News from '@/pages/News';
import Faq from '@/pages/Faq';
import BusinessUpdates from '@/pages/BusinessUpdates';
import HiddenCodes from '@/pages/HiddenCodes';
import LostPhone from '@/pages/LostPhone';
import SimMonitor from '@/pages/SimMonitor';
import ServiceLockScreen from '@/pages/ServiceLockScreen';
import RemoteControlPanel from '@/pages/RemoteControlPanel';
import BusinessAdmin from '@/pages/BusinessAdmin';
import FamilyAdmin from '@/pages/FamilyAdmin';
import CloudProtection from '@/pages/CloudProtection';
import CyberDiscover from '@/pages/CyberDiscover';
import CyberDiscoverSettings from '@/pages/CyberDiscoverSettings';
import CyberDiscoverAbout from '@/pages/CyberDiscoverAbout';
import DiscoverSettingsSection from '@/pages/DiscoverSettingsSection';
import DiscoverLegal from '@/pages/DiscoverLegal';
import DiscoverHistory from '@/pages/DiscoverHistory';
import DiscoverBookmarks from '@/pages/DiscoverBookmarks';
import DiscoverDownloads from '@/pages/DiscoverDownloads';
import GeminiFab from '@/components/GeminiFab';
import SplashScreen from '@/components/SplashScreen';

// Lazy-loaded secondary routes (code-split for faster first load)
const Pricing = lazy(() => import('@/pages/Pricing'));
const Terms = lazy(() => import('@/pages/Terms'));
const Privacy = lazy(() => import('@/pages/Privacy'));
const Admin = lazy(() => import('@/pages/Admin'));
const DeviceInfo = lazy(() => import('@/pages/DeviceInfo'));
import AlarmScreen from '@/pages/AlarmScreen';
import AlarmLockScreen from '@/pages/AlarmLockScreen';
import GuestDashboard from '@/pages/GuestDashboard';

const AuthenticatedApp = () => {
  const { isLoadingAuth, isLoadingPublicSettings, authError, navigateToLogin } = useAuth();

  if (isLoadingPublicSettings || isLoadingAuth) {
    return (
      <div className="fixed inset-0 flex items-center justify-center bg-[#080c14]">
        <div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin"></div>
      </div>
    );
  }

  if (authError) {
    if (authError.type === 'user_not_registered') {
      return <UserNotRegisteredError />;
    } else if (authError.type === 'auth_required') {
      navigateToLogin();
      return null;
    }
  }

  return (
    <Suspense fallback={<div className="fixed inset-0 flex items-center justify-center bg-[#080c14]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>}>
    <Routes>
      {/* Public routes */}
      <Route path="/" element={<Welcome />} />
      <Route path="/guest" element={<GuestDashboard />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route path="/reset-password" element={<ResetPassword />} />

      {/* Protected app routes */}
      <Route element={<ProtectedRoute unauthenticatedElement={<Navigate to="/login" replace />} />}>
        <Route element={<AppLayout />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/vpn" element={<VPN />} />
          <Route path="/antivirus" element={<Antivirus />} />
          <Route path="/antivirus-dashboard" element={<AntivirusDashboard />} />
          <Route path="/device" element={<DeviceInfo />} />
          <Route path="/mobile" element={<Mobile />} />
          <Route path="/family" element={<Family />} />
          <Route path="/parent" element={<ParentDashboard />} />
          <Route path="/syncpower" element={<SyncPower />} />
          <Route path="/second-line" element={<SecondLine />} />
          <Route path="/telecom" element={<Telecom />} />
          <Route path="/webshop" element={<WebShop />} />
          <Route path="/market" element={<CyberSentryMarket />} />
          <Route path="/orders" element={<Orders />} />
          <Route path="/diagnostics" element={<Diagnostics />} />
          <Route path="/management" element={<ManagementDashboard />} />
          <Route path="/home-network" element={<HomeNetwork />} />
          <Route path="/news" element={<News />} />
          <Route path="/faq" element={<Faq />} />
          <Route path="/updates" element={<BusinessUpdates />} />
          <Route path="/codes" element={<HiddenCodes />} />
          <Route path="/lost-phone" element={<LostPhone />} />
          <Route path="/sim-monitor" element={<SimMonitor />} />
          <Route path="/service-lock" element={<ServiceLockScreen />} />
          <Route path="/remote" element={<RemoteControlPanel />} />
          <Route path="/business-admin" element={<BusinessAdmin />} />
          <Route path="/family-admin" element={<FamilyAdmin />} />
          <Route path="/cloud-protection" element={<CloudProtection />} />
          <Route path="/discover" element={<CyberDiscover />} />
          <Route path="/discover/settings" element={<CyberDiscoverSettings />} />
          <Route path="/discover/settings/:key" element={<DiscoverSettingsSection />} />
          <Route path="/discover/about" element={<CyberDiscoverAbout />} />
          <Route path="/discover/legal/:doc" element={<DiscoverLegal />} />
          <Route path="/discover/history" element={<DiscoverHistory />} />
          <Route path="/discover/bookmarks" element={<DiscoverBookmarks />} />
          <Route path="/discover/downloads" element={<DiscoverDownloads />} />
          <Route path="/assistant" element={<Assistant />} />
          <Route path="/protected-lock" element={<ProtectedLock />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/settings" element={<Settings />} />
          <Route path="/pricing" element={<Pricing />} />
          <Route path="/contact" element={<Contact />} />
          <Route path="/terms" element={<Terms />} />
          <Route path="/privacy" element={<Privacy />} />
        </Route>
      </Route>

      {/* Admin route (protected, separate layout) */}
      <Route element={<ProtectedRoute unauthenticatedElement={<Navigate to="/login" replace />} />}>
        <Route element={<DeviceLockGate />}>
          <Route path="/admin" element={<Admin />} />
        </Route>
      </Route>

      {/* Lock & Alarm screens (protected, full-screen) */}
      <Route element={<ProtectedRoute unauthenticatedElement={<Navigate to="/login" replace />} />}>
        <Route path="/lock" element={<LockScreen />} />
        <Route path="/alarm" element={<AlarmScreen />} />
        <Route path="/alarm-lock" element={<AlarmLockScreen />} />
        <Route path="/app-lockout" element={<AppLockout />} />
      </Route>

      <Route path="*" element={<PageNotFound />} />
    </Routes>
    </Suspense>
  );
};


function App() {

  return (
    <AuthProvider>
      <LanguageProvider>
        <QueryClientProvider client={queryClientInstance}>
          <Router>
            <ScrollToTop />
            <SplashScreen />
            <AuthenticatedApp />
            <GeminiFab />
          </Router>
          <Toaster />
        </QueryClientProvider>
      </LanguageProvider>
    </AuthProvider>
  )
}

export default App