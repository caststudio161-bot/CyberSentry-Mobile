import { createClient } from '@base44/sdk';
import { appParams } from '@/lib/app-params';
import { ADMIN_LOGIN_EMAIL } from '@/lib/packages';

const { appId, token, functionsVersion, appBaseUrl } = appParams;
const hasRealBackend = typeof appBaseUrl === 'string' && appBaseUrl.startsWith('http');

// Helper to access LocalStorage safely
const storage = {
  get: (key, fallback) => {
    try {
      const val = localStorage.getItem(`spc_${key}`);
      return val ? JSON.parse(val) : fallback;
    } catch {
      return fallback;
    }
  },
  set: (key, val) => {
    try {
      localStorage.setItem(`spc_${key}`, JSON.stringify(val));
    } catch {}
  },
};

// Seed initial profiles and devices if not present
const initSeedData = () => {
  const existingProfiles = storage.get('UserProfile', null);
  if (!existingProfiles) {
    storage.set('UserProfile', [
      {
        id: 'prof_admin',
        first_name: 'Admin',
        last_name: 'SyncPower',
        email: ADMIN_LOGIN_EMAIL,
        phone: '+44 7700 900000',
        country: 'United Kingdom',
        language: 'en',
        package_tier: 'ultimate',
        account_role: 'business_admin',
        admin_panel_unlocked: true,
        license_key: 'SPC-ADMIN-2026-KEY',
        max_devices: 50,
        account_status: 'active',
        alarm_pin: '12345',
        alarm_pin_is_factory: false,
        alarm_mode: 'lock_screen',
        created_date: new Date().toISOString(),
      },
    ]);
  }

  const existingDevices = storage.get('Device', null);
  if (!existingDevices) {
    storage.set('Device', [
      {
        id: 'dev_1',
        name: 'Primary Workstation Galaxy S24',
        model: 'SM-S928B',
        platform: 'Android 14',
        status: 'protected',
        battery: 88,
        ip: '192.168.1.105',
        last_scan: new Date().toISOString(),
        created_date: new Date().toISOString(),
      },
      {
        id: 'dev_2',
        name: 'Field Tablet iPad Pro',
        model: 'A2378',
        platform: 'iPadOS 17.5',
        status: 'protected',
        battery: 94,
        ip: '192.168.1.112',
        last_scan: new Date().toISOString(),
        created_date: new Date().toISOString(),
      },
    ]);
  }

  const existingScanLogs = storage.get('ScanLog', null);
  if (!existingScanLogs) {
    storage.set('ScanLog', [
      {
        id: 'scan_1',
        scan_type: 'full',
        status: 'clean',
        threats_found: 0,
        items_scanned: 18450,
        created_date: new Date().toISOString(),
      },
    ]);
  }

  const existingBanners = storage.get('AdBanner', null);
  if (!existingBanners) {
    storage.set('AdBanner', [
      {
        id: 'banner_1',
        title: 'Upgrade to SyncPower CyberSentry Business',
        description: 'Complete endpoint protection for up to 50 corporate devices.',
        active: true,
        updated_date: new Date().toISOString(),
      },
    ]);
  }
};

if (typeof window !== 'undefined') {
  initSeedData();
}

// In-memory subscribers for entities
const entitySubscribers = new Map();

function notifySubscribers(entityName, event) {
  const cbs = entitySubscribers.get(entityName) || [];
  cbs.forEach((cb) => {
    try {
      cb(event);
    } catch (e) {
      console.error(`Subscriber error for ${entityName}:`, e);
    }
  });
}

const mockConversations = new Map();
const conversationSubscribers = new Map();

function notifyConversation(conversationId) {
  const conversation = mockConversations.get(conversationId);
  if (!conversation) return;
  (conversationSubscribers.get(conversationId) || []).forEach((callback) => {
    try {
      callback(conversation);
    } catch (error) {
      console.error(`Conversation subscriber error for ${conversationId}:`, error);
    }
  });
}

function buildMockLlmResponse(prompt = "", responseJsonSchema) {
  const text = String(prompt).toLowerCase();
  const polish = /jesteś|użytkownik:|pomoc|polsku|polski|komputer/.test(text);

  if (responseJsonSchema?.properties?.commands) {
    const slow = /woln|procesor|cpu|pamieć|pamięć|ram|memory|hang|freeze/.test(text);
    const network = /sieć|sieci|internet|wifi|wi-fi|dns|connection/.test(text);
    const malware = /wiru|malware|złośliw|trojan|podejrz|bezpieczeń/.test(text);
    const commands = slow
      ? ["tasklist /v", "wmic cpu get loadpercentage", "sfc /scannow"]
      : network
        ? ["ipconfig /all", "ping 1.1.1.1", "netsh winsock reset"]
        : malware
          ? ["Windows Security > Protection history", "sfc /verifyonly"]
          : ["systeminfo", "ipconfig /all", "sfc /verifyonly"];

    return {
      commands,
      analysis: polish
        ? "Na podstawie zgłoszenia wstępnie sprawdzamy działanie systemu i warstwy sieciowej. Polecenia są diagnostyczne i nie zmieniają danych."
        : "The report suggests a system or network check. These commands are diagnostic and do not modify user data.",
      recommendations: polish
        ? ["Uruchom polecenia po kolei i zapisz ich wynik.", "Nie wykonuj poleceń wymagających restartu bez potwierdzenia.", "Jeśli problem się powtarza, prześlij logi diagnostyczne."]
        : ["Run the commands one by one and keep the output.", "Do not restart or change system settings without confirmation.", "Send the diagnostics if the issue continues."],
      risk: slow || malware ? "medium" : "low",
    };
  }

  if (/vpn|tunnel|sieci/.test(text)) {
    return { response: polish
      ? "W sekcji VPN wybierz serwer, sprawdź status połączenia i ponów próbę po zmianie sieci. Jeśli połączenie spada, włącz ponowne łączenie i sprawdź DNS. Nie wyłączaj ochrony, aby obejść problem."
      : "Open the VPN section, select a server, and test the connection again. If it drops, retry on another network and verify DNS settings." };
  }
  if (/virus|antywirus|scan|scan|zagroż|threat/.test(text)) {
    return { response: polish
      ? "Uruchom pełne skanowanie w Antywirusie i poczekaj na zakończenie. Po wynikach przenieś wykryte elementy do kwarantanny zamiast usuwać pliki ręcznie."
      : "Run a full antivirus scan and wait for completion. Move detected items to quarantine instead of deleting files manually." };
  }
  if (/esim|numer|sms|telefon|sim/.test(text)) {
    return { response: polish
      ? "W sekcji SyncPower Mobile wybierz odpowiednią kartę lub numer, potem sprawdź kontrakt i status instalacji eSIM. Jeśli kod QR nie działa, odczytaj ponownie profil lub uruchom instalację od nowa."
      : "Open SyncPower Mobile, select the number or eSIM profile, and verify the contract and installation status." };
  }
  if (/brief|statystyk|raport|pulpit|dashboard/.test(text)) {
    return { response: polish
      ? "Dzisiejszy brief: sprawdź Ochronę urządzenia, ostatnie skanowanie, status VPN i alerty sieciowe. Najpierw obsłuż elementy oznaczone jako zagrożenie lub wymagające działania."
      : "Today's brief: check device protection, the latest scan, VPN status, and network alerts. Resolve items marked as threats or requiring action first." };
  }
  return { response: polish
    ? "Rozumiem. Opisz konkretnie ekran, na którym jesteś, oczekiwany rezultat i tekst błędu. Powiem, jaki przycisk lub ustawienie sprawdzić i co zadziałało nieprawidłowo."
    : "I understand. Please provide the screen, expected result, and exact error message. I will give practical steps for that situation." };
}

function createEntityRepository(entityName) {
  return {
    list: async (sort, limit) => {
      let items = storage.get(entityName, []);
      if (sort && typeof sort === 'string') {
        const desc = sort.startsWith('-');
        const field = desc ? sort.slice(1) : sort;
        items = [...items].sort((a, b) => {
          const va = a[field] ?? '';
          const vb = b[field] ?? '';
          return desc ? (vb > va ? 1 : -1) : va > vb ? 1 : -1;
        });
      }
      if (typeof limit === 'number') {
        items = items.slice(0, limit);
      }
      return items;
    },

    filter: async (query = {}, sort, limit) => {
      let items = storage.get(entityName, []);
      items = items.filter((item) => {
        return Object.entries(query).every(([k, v]) => item[k] === v);
      });
      if (sort && typeof sort === 'string') {
        const desc = sort.startsWith('-');
        const field = desc ? sort.slice(1) : sort;
        items = [...items].sort((a, b) => {
          const va = a[field] ?? '';
          const vb = b[field] ?? '';
          return desc ? (vb > va ? 1 : -1) : va > vb ? 1 : -1;
        });
      }
      if (typeof limit === 'number') {
        items = items.slice(0, limit);
      }
      return items;
    },

    get: async (id) => {
      const items = storage.get(entityName, []);
      return items.find((item) => item.id === id) || null;
    },

    create: async (data) => {
      const items = storage.get(entityName, []);
      const newItem = {
        id: data.id || `ent_${Date.now()}_${Math.random().toString(36).substring(2, 7)}`,
        created_date: new Date().toISOString(),
        updated_date: new Date().toISOString(),
        ...data,
      };
      items.push(newItem);
      storage.set(entityName, items);
      notifySubscribers(entityName, { type: 'create', data: newItem });
      return newItem;
    },

    bulkCreate: async (dataList) => {
      const items = storage.get(entityName, []);
      const newItems = dataList.map((data) => ({
        id: data.id || `ent_${Date.now()}_${Math.random().toString(36).substring(2, 7)}`,
        created_date: new Date().toISOString(),
        updated_date: new Date().toISOString(),
        ...data,
      }));
      items.push(...newItems);
      storage.set(entityName, items);
      newItems.forEach((item) => notifySubscribers(entityName, { type: 'create', data: item }));
      return newItems;
    },

    update: async (id, data) => {
      const items = storage.get(entityName, []);
      const index = items.findIndex((i) => i.id === id);
      if (index === -1) {
        throw new Error(`Record ${id} not found in ${entityName}`);
      }
      const updatedItem = {
        ...items[index],
        ...data,
        updated_date: new Date().toISOString(),
      };
      items[index] = updatedItem;
      storage.set(entityName, items);
      notifySubscribers(entityName, { type: 'update', data: updatedItem });
      return updatedItem;
    },

    delete: async (id) => {
      let items = storage.get(entityName, []);
      items = items.filter((i) => i.id !== id);
      storage.set(entityName, items);
      notifySubscribers(entityName, { type: 'delete', id });
      return { success: true };
    },

    subscribe: (callback) => {
      if (!entitySubscribers.has(entityName)) {
        entitySubscribers.set(entityName, []);
      }
      entitySubscribers.get(entityName).push(callback);
      return () => {
        const cbs = entitySubscribers.get(entityName) || [];
        entitySubscribers.set(
          entityName,
          cbs.filter((cb) => cb !== callback)
        );
      };
    },
  };
}

// Proxied entity repository cache
const entityCache = new Map();
const entitiesProxy = new Proxy(
  {},
  {
    get: (_, entityName) => {
      if (typeof entityName === 'symbol') return undefined;
      if (!entityCache.has(entityName)) {
        entityCache.set(entityName, createEntityRepository(entityName));
      }
      return entityCache.get(entityName);
    },
  }
);

// Mock Client Implementation
const mockBase44Client = {
  app: {
    getPublicSettings: async () => ({
      id: appId || 'spc-cybersentry-app',
      public_settings: {
        registration_open: true,
        brand_name: 'SyncPower CyberSentry',
      },
    }),
  },

  auth: {
    me: async () => {
      const token = localStorage.getItem('base44_access_token') || localStorage.getItem('token');
      if (!token) {
        const err = new Error('Unauthorized');
        err.status = 401;
        throw err;
      }
      const savedUser = storage.get('current_user', null);
      if (savedUser) return savedUser;

      // Default active admin user
      const defaultUser = {
        id: 'user_admin_001',
        email: ADMIN_LOGIN_EMAIL,
        full_name: 'SyncPower Administrator',
        role: 'admin',
        account_role: 'business_admin',
        created_date: new Date().toISOString(),
      };
      storage.set('current_user', defaultUser);
      return defaultUser;
    },

    updateMe: async (data) => {
      const user = await mockBase44Client.auth.me();
      const updated = { ...user, ...data };
      storage.set('current_user', updated);
      return updated;
    },

    isAuthenticated: async () => {
      const token = localStorage.getItem('base44_access_token') || localStorage.getItem('token');
      return !!token;
    },

    loginViaEmailPassword: async (email, password) => {
      const normalizedEmail = email?.trim().toLowerCase();
      const isAdmin =
        normalizedEmail === ADMIN_LOGIN_EMAIL.toLowerCase() &&
        Boolean(password && password.length >= 6);

      const registeredUsers = storage.get('registered_users', []);
      const userMatch = registeredUsers.find(
        (u) => u.email.toLowerCase() === normalizedEmail && u.password === password
      );

      if (!isAdmin && !userMatch) {
        const err = new Error('Invalid email or password');
        err.status = 401;
        throw err;
      }

      const user = {
        id: isAdmin ? 'user_admin_001' : (userMatch?.id || `user_${Date.now()}`),
        email: email,
        full_name: isAdmin ? 'SyncPower Administrator' : (userMatch?.full_name || email.split('@')[0]),
        role: isAdmin ? 'admin' : 'user',
        account_role: isAdmin ? 'business_admin' : 'home_user',
      };

      const token = `token_mock_${Date.now()}`;
      localStorage.setItem('base44_access_token', token);
      localStorage.setItem('token', token);
      storage.set('current_user', user);
      return { access_token: token, user };
    },

    register: async ({ email, password }) => {
      const users = storage.get('registered_users', []);
      const normalized = email?.trim().toLowerCase();
      const existing = users.find((u) => u.email.toLowerCase() === normalized);
      if (existing) {
        // Allow re-registering or updating password for seamless developer testing
        existing.password = password;
        storage.set('registered_users', users);
        return { success: true };
      }
      users.push({
        id: `user_${Date.now()}`,
        email: email,
        password: password,
        created_date: new Date().toISOString(),
      });
      storage.set('registered_users', users);
      return { success: true };
    },

    verifyOtp: async ({ email, otpCode }) => {
      const token = `token_mock_${Date.now()}`;
      localStorage.setItem('base44_access_token', token);
      localStorage.setItem('token', token);
      const user = {
        id: `user_${Date.now()}`,
        email: email,
        full_name: email.split('@')[0],
        role: email.toLowerCase() === ADMIN_LOGIN_EMAIL.toLowerCase() ? 'admin' : 'user',
      };
      storage.set('current_user', user);
      return { access_token: token, user };
    },

    setToken: async (tok) => {
      if (tok) {
        localStorage.setItem('base44_access_token', tok);
        localStorage.setItem('token', tok);
      }
    },

    logout: (redirectUrl) => {
      localStorage.removeItem('base44_access_token');
      localStorage.removeItem('token');
      storage.set('current_user', null);
      function isSafeRedirectUrl( url ) {
        if ( ! url ) { return false; }
        try {
          var parsed = new URL( String( url ).replace( /[\t\n\r]/g, '' ), window.location.origin );
          return parsed.origin === window.location.origin && ( parsed.protocol === 'http:' || parsed.protocol === 'https:' );
        } catch ( e ) { return false; }
      }
      if (isSafeRedirectUrl(redirectUrl)) {
        window.location.href = redirectUrl;
      }
    },

    redirectToLogin: (returnUrl) => {
      window.location.href = `/login${returnUrl ? `?returnTo=${encodeURIComponent(returnUrl)}` : ''}`;
    },

    resetPasswordRequest: async ({ email }) => ({ success: true }),
    resetPassword: async ({ email, password, token }) => ({ success: true }),
  },

  entities: entitiesProxy,

  functions: {
    invoke: async (name, args = {}) => {
      switch (name) {
        case 'getCloudConnectionStatus':
          return {
            providers: [
              { key: 'one_drive', label: 'OneDrive', connected: true, scopes: ['Files.Read', 'Files.ReadWrite'], note: '' },
              { key: 'googledrive', label: 'Google Drive', connected: true, scopes: ['https://www.googleapis.com/auth/drive.readonly'], note: '' },
            ],
            checked_at: new Date().toISOString(),
          };

        case 'scanCloudFiles':
          return { scanned: 142, threats_found: 0, status: 'clean', timestamp: new Date().toISOString() };

        case 'deleteCloudThreat':
          return { success: true, removed: true };

        case 'fetchVpnGateServers':
          return {
            servers: [
              { country: 'United Kingdom', ip: '212.227.208.188', ping: 14, speed: '980 Mbps', uptime: '99.9%' },
              { country: 'Germany', ip: '185.220.101.5', ping: 22, speed: '850 Mbps', uptime: '99.8%' },
              { country: 'United States', ip: '104.244.72.115', ping: 75, speed: '920 Mbps', uptime: '99.7%' },
              { country: 'Poland', ip: '194.187.249.2', ping: 28, speed: '790 Mbps', uptime: '99.9%' },
              { country: 'Japan', ip: '133.242.180.12', ping: 140, speed: '650 Mbps', uptime: '99.6%' },
            ],
          };

        case 'checkHostStatus':
          return { status: 'online', latency_ms: 18, ip: '212.227.208.188' };

        case 'syncpowerReserveNumbers':
          return { success: true, numbers: ['+44 7700 900123', '+44 7700 900456'] };

        case 'reserveVirtualNumber':
          return { 
            success: true, 
            number: '+44 7700 900123',
            type: 'mobile',
            contractId: `CNTR-${Date.now()}`,
            data: {
              issuedAt: new Date().toISOString(),
              expiresAt: new Date(Date.now() + 31536000000).toISOString()
            }
          };
        
        case 'reserveLandline':
          return { 
            success: true, 
            number: '+44 20 7946 0999',
            type: 'landline',
            contractId: `CNTR-LL-${Date.now()}`,
          };

        case 'registerNumberRegulatory':
          return {
            success: true,
            registrationId: `REG-${Date.now()}`,
            status: 'REGISTERED_GLOBAL',
            timestamp: new Date().toISOString()
          };
        
        case 'handleVoipCallAction':
          // action: hold, resume, reject
          return { success: true, newStatus: args.action === 'hold' ? 'on_hold' : 'active' };

        case 'createTopUpCheckout':
          return { checkout_url: '#' };

        case 'grantWelcomeBonus':
          return { bonus_credited: true, amount: 10 };

        case 'runAutoScanAudit':
          return { scan_id: 'scan_' + Date.now(), status: 'completed', threats: 0 };

        case 'deleteMyAccount':
          mockBase44Client.auth.logout();
          return { success: true };

        case 'sendDailyDigest':
        case 'sendLoginAlert':
        case 'sendUpdateReport':
          return { success: true, delivered: true };

        case 'verifyLeakScan':
          return { verified: true, leaks_detected: 0 };

        default:
          return { success: true };
      }
    },
  },

  integrations: {
    Core: {
      SendEmail: async (payload) => ({ success: true, messageId: `msg_${Date.now()}` }),
      UploadPublicFile: async (payload) => ({
        url: 'https://images.unsplash.com/photo-1563986768609-322da13575f3?w=800',
        fileName: payload?.file?.name || 'document.pdf',
      }),
      InvokeLLM: async ({ prompt, response_json_schema }) =>
        buildMockLlmResponse(prompt, response_json_schema),
    },
  },

  agents: {
    createConversation: async (data) => {
      const conversation = {
        id: `conv_${Date.now()}`,
        created_date: new Date().toISOString(),
        messages: [],
        ...data,
      };
      mockConversations.set(conversation.id, conversation);
      return conversation;
    },
    addMessage: async (conversationOrId, message) => {
      const conversationId = typeof conversationOrId === 'string' ? conversationOrId : conversationOrId?.id;
      const conversation = mockConversations.get(conversationId);
      if (!conversation) throw new Error('Conversation not found');

      const userMessage = {
        id: `msg_${Date.now()}_u`,
        role: message.role || 'user',
        content: message.content || '',
      };
      conversation.messages.push(userMessage);

      const assistantMessage = {
        id: `msg_${Date.now()}_a`,
        role: 'assistant',
        content: buildMockLlmResponse(`Jesteś administracyjnym agentem aplikacji. Użytkownik: ${userMessage.content}`).response,
      };
      conversation.messages.push(assistantMessage);
      notifyConversation(conversationId);
      return assistantMessage;
    },
    subscribeToConversation: (conversationId, callback) => {
      if (!conversationSubscribers.has(conversationId)) {
        conversationSubscribers.set(conversationId, new Set());
      }
      conversationSubscribers.get(conversationId).add(callback);
      return () => conversationSubscribers.get(conversationId)?.delete(callback);
    },
  },
};

export const base44 = hasRealBackend
  ? createClient({
      appId,
      token,
      functionsVersion,
      serverUrl: '',
      appBaseUrl,
    })
  : mockBase44Client;
