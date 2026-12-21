import { createRequire } from "node:module";
import { test, before, after, beforeEach } from "node:test";
import fs from "node:fs";

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_sentry_123";
const BOB_UID = "bob_attacker_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any CyberSentry collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("devices").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("invoices").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("devices").doc("dev_1").set({
      userId: ALICE_UID,
      name: "Rogue Device",
      platform: "PC",
      osInfo: "Windows 11",
      originalSoftwareVerified: true,
      guard24hActive: true,
      vpnActive: false,
      remoteWipePending: false,
      wiped: false,
      securityScore: 95,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can create and partially update SecurityProfile, Family Devices, and Billing Invoices", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      alertEmail: "alice@example.com",
      emergencyPinConfigured: true,
      guard24hEnabled: true,
      autoUpdatesEnabled: true,
      definitionVersion: "2026.12.08-v4",
      protectionCodeHash: "CS-8A4F-991C",
      lastAuditScore: 96,
      planTier: "FREE",
      preferredPayment: "STRIPE",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planTier: "ULTIMATE",
      billingFullName: "Alice Nowak",
      billingTaxId: "PL1234567890",
      preferredPayment: "PAYPAL",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("dev_mama").set({
      userId: ALICE_UID,
      name: "Mama Phone",
      platform: "MOBILE",
      osInfo: "Android 15",
      originalSoftwareVerified: true,
      guard24hActive: true,
      vpnActive: true,
      remoteWipePending: false,
      wiped: false,
      securityScore: 97,
      ownerName: "Mama",
      familyRole: "FAMILY",
      latitude: 52.2297,
      longitude: 21.0122,
      liveTrackEnabled: true,
      remoteLockActive: false,
      soundAlarmActive: false,
      cameraStatus: "IDLE",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("dev_mama").update({
      latitude: 52.2315,
      longitude: 21.0191,
      remoteLockActive: true,
      soundAlarmActive: true,
      cameraStatus: "PHOTO_CAPTURED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("invoices").doc("inv_1").set({
      userId: ALICE_UID,
      invoiceNumber: "INV-2026-1001",
      planTier: "ULTIMATE",
      billingCycle: "MONTHLY",
      amountUsd: 16.25,
      taxUsd: 3.74,
      totalUsd: 19.99,
      paymentProvider: "PAYPAL",
      transactionRef: "PP-882910-XYZ",
      customerName: "Alice Nowak",
      customerEmail: "alice@example.com",
      customerAddress: "Warsaw, Poland",
      taxId: "PL1234567890",
      status: "PAID",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("invoices").doc("inv_pro_unified").set({
      userId: ALICE_UID,
      invoiceNumber: "CS-2026-PRO1",
      planTier: "PRO",
      billingCycle: "MONTHLY",
      amountUsd: 9.99,
      taxUsd: 2.3,
      totalUsd: 12.29,
      paymentProvider: "PAYPAL",
      transactionRef: "TX-PRO-1",
      customerName: "Alice",
      customerEmail: "alice@example.com",
      customerAddress: "London",
      taxId: "",
      status: "PAID",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("invoices").doc("inv_biz_unified").set({
      userId: ALICE_UID,
      invoiceNumber: "CS-2026-BIZ1",
      planTier: "BUSINESS",
      billingCycle: "YEARLY",
      amountUsd: 449.99,
      taxUsd: 103.5,
      totalUsd: 553.49,
      paymentProvider: "STRIPE",
      transactionRef: "TX-BIZ-1",
      customerName: "Alice Corp",
      customerEmail: "alice@example.com",
      customerAddress: "London",
      taxId: "GB123456789",
      status: "PAID",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Shadow fields, extra id field, invalid planTier, and cross-user invoice reads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      alertEmail: "alice@example.com",
      emergencyPinConfigured: true,
      guard24hEnabled: true,
      autoUpdatesEnabled: true,
      definitionVersion: "2026.12.08-v4",
      protectionCodeHash: "CS-8A4F-991C",
      lastAuditScore: 96,
      planTier: "HACKED_FREE_VIP",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("invoices").doc("inv_bad").set({
      id: "inv_bad",
      userId: ALICE_UID,
      invoiceNumber: "INV-BAD",
      planTier: "PREMIUM",
      billingCycle: "MONTHLY",
      amountUsd: 9.99,
      taxUsd: 0.0,
      totalUsd: 9.99,
      paymentProvider: "STRIPE",
      transactionRef: "TX-1",
      customerName: "Alice",
      customerEmail: "alice@example.com",
      customerAddress: "Warsaw",
      taxId: "",
      status: "PAID",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("invoices").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("devices").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("vaultCredentials").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("scannedFiles").get());
});

test("Authenticated owner can update audioAlertsEnabled and write vaultCredentials and scannedFiles", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      alertEmail: "alice@example.com",
      emergencyPinConfigured: true,
      guard24hEnabled: true,
      autoUpdatesEnabled: true,
      definitionVersion: "2026.12.08-v4",
      protectionCodeHash: "CS-8A4F-991C",
      lastAuditScore: 96,
      audioAlertsEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      audioAlertsEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vaultCredentials").doc("cred_1").set({
      userId: ALICE_UID,
      serviceName: "GitHub",
      username: "alice",
      encryptedPass: "Cs9#mK2vL8!",
      strengthScore: 95,
      strengthLabel: "UNBREAKABLE",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("scannedFiles").doc("scan_1").set({
      userId: ALICE_UID,
      fileName: "report.pdf",
      sizeBytes: 2048,
      sha256: "abcdef1234567890",
      clean: true,
      summary: "No threats found",
      createdAt: created,
    })
  );
});

test("CyberSentry TV Canva broadcastConfig is writable ONLY by verified Google admin skolawa8@gmail.com", async () => {
  const adminDb = testEnv.authenticatedContext("admin_skolawa", {
    email: "skolawa8@gmail.com",
    email_verified: true,
  }).firestore();
  const regularUserDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("fake_admin", {
    email: "skolawa8@gmail.com",
    email_verified: false,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const validConfig = {
    channelId: "cybersentry_tv",
    canvaGraphicUrl: "https://images.canva.com/cybersentry-bumper.png",
    themeIndex: 1,
    featuredPromoTime: "16:00 • 4:00 PM",
    featuredPromoTitle: "How Fix Your Screen",
    updatedByEmail: "skolawa8@gmail.com",
    updatedAt: new Date(Date.now() - 1000),
  };

  // Unauthenticated, regular user, and unverified token must be denied writes
  await assertFails(unauthDb.collection("broadcastConfig").doc("cybersentry_tv").set(validConfig));
  await assertFails(regularUserDb.collection("broadcastConfig").doc("cybersentry_tv").set(validConfig));
  await assertFails(unverifiedAdminDb.collection("broadcastConfig").doc("cybersentry_tv").set(validConfig));

  // Verified admin skolawa8@gmail.com succeeds
  await assertSucceeds(adminDb.collection("broadcastConfig").doc("cybersentry_tv").set(validConfig));

  // Regular signed-in viewer can read live station branding (get only, not list)
  await assertSucceeds(regularUserDb.collection("broadcastConfig").doc("cybersentry_tv").get());
  await assertFails(regularUserDb.collection("broadcastConfig").get());
  await assertFails(unauthDb.collection("broadcastConfig").doc("cybersentry_tv").get());

  // Nobody can delete or inject non-HTTPS Canva URL
  await assertFails(adminDb.collection("broadcastConfig").doc("cybersentry_tv").delete());
  await assertFails(
    adminDb.collection("broadcastConfig").doc("cybersentry_tv").set({
      ...validConfig,
      canvaGraphicUrl: "http://insecure.example.com/bad.png",
    })
  );
});

test("CyberSentry TV broadcastStudioItems (intros, ads, custom videos, Canva) are writable ONLY by verified admin skolawa8@gmail.com", async () => {
  const adminDb = testEnv.authenticatedContext("admin_skolawa", {
    email: "skolawa8@gmail.com",
    email_verified: true,
  }).firestore();
  const regularUserDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const now = new Date(Date.now() - 2000);
  const validItem = {
    title: "CyberSentry Station Intro HD",
    subtitle: "Official Canva Broadcast Opener",
    itemType: "STATION_INTRO",
    mediaFormat: "CANVA_IMAGE",
    mediaUrl: "https://images.canva.com/cybersentry-intro-hd.png",
    category: "ALL",
    airTime: "AUTO",
    durationSeconds: 8,
    enabled: true,
    orderIndex: 0,
    createdByEmail: "skolawa8@gmail.com",
    createdAt: now,
    updatedAt: now,
  };

  // Unauthenticated and regular users cannot create
  await assertFails(unauthDb.collection("broadcastStudioItems").doc("studio_1").set(validItem));
  await assertFails(regularUserDb.collection("broadcastStudioItems").doc("studio_1").set(validItem));

  // Admin cannot inject non-HTTPS URL or invalid itemType
  await assertFails(
    adminDb.collection("broadcastStudioItems").doc("studio_bad_url").set({
      ...validItem,
      mediaUrl: "http://insecure.example.com/ad.mp4",
    })
  );
  await assertFails(
    adminDb.collection("broadcastStudioItems").doc("studio_bad_type").set({
      ...validItem,
      itemType: "UNKNOWN_TYPE",
    })
  );

  // Admin creates, updates, and regular signed-in viewer reads list + doc
  await assertSucceeds(adminDb.collection("broadcastStudioItems").doc("studio_1").set(validItem));
  await assertSucceeds(regularUserDb.collection("broadcastStudioItems").get());
  await assertSucceeds(regularUserDb.collection("broadcastStudioItems").doc("studio_1").get());
  await assertFails(unauthDb.collection("broadcastStudioItems").get());

  // Regular user cannot update or delete
  await assertFails(
    regularUserDb.collection("broadcastStudioItems").doc("studio_1").update({
      enabled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(regularUserDb.collection("broadcastStudioItems").doc("studio_1").delete());

  // Admin can update and delete
  await assertSucceeds(
    adminDb.collection("broadcastStudioItems").doc("studio_1").update({
      enabled: false,
      durationSeconds: 12,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("broadcastStudioItems").doc("studio_1").delete());
});

test("Owner can update phoneNumber, paymentMethodLabel, alertEmail, and billingCountry on SecurityProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      alertEmail: "alice@example.com",
      emergencyPinConfigured: true,
      guard24hEnabled: true,
      autoUpdatesEnabled: true,
      definitionVersion: "2026.12.08-v4.2",
      protectionCodeHash: "CS-8A4F-991C",
      lastAuditScore: 96,
      billingCountry: "United Kingdom",
      phoneNumber: "+44 7700 900123",
      preferredPayment: "GOOGLE_PAY",
      paymentMethodLabel: "Google Pay •••• 4242",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      alertEmail: "alice.alerts@example.com",
      phoneNumber: "+44 7700 900999",
      billingCountry: "United Kingdom",
      preferredPayment: "PAYPAL",
      paymentMethodLabel: "PayPal (alice@example.com)",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Admin payout settings (/adminPayoutConfig) and merchant checkout routing (/checkoutConfig) enforce strict admin-only access", async () => {
  const adminDb = testEnv.authenticatedContext("admin_skolawa", {
    email: "skolawa8@gmail.com",
    email_verified: true,
  }).firestore();
  const regularUserDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("unverified_admin", {
    email: "skolawa8@gmail.com",
    email_verified: false,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const validAdminPayout = {
    adminEmail: "skolawa8@gmail.com",
    paypalPayoutEmail: "cybersentry-it@outlook.com",
    paypalSynced: true,
    googlePayMerchantId: "BCR2DN4T-SYNCPOWER",
    googlePaySynced: true,
    bankAccountHolder: "SyncPower Dev&IT Solutions",
    bankName: "Barclays UK",
    bankAccountMasked: "GB** **** **** 4092",
    payoutCardLabel: "Visa Business •••• 8841",
    autoRouteAllSubscriptionsToPayPal: true,
    updatedAt: new Date(Date.now() - 1000),
  };

  const validPublicCheckout = {
    merchantDisplayName: "SyncPower Dev&IT Solutions",
    paypalMerchantEmail: "cybersentry-it@outlook.com",
    payoutRoutingEnabled: true,
    updatedByEmail: "skolawa8@gmail.com",
    updatedAt: new Date(Date.now() - 1000),
  };

  // Unauthenticated, regular user, and unverified admin CANNOT write adminPayoutConfig or checkoutConfig
  await assertFails(unauthDb.collection("adminPayoutConfig").doc("primary").set(validAdminPayout));
  await assertFails(regularUserDb.collection("adminPayoutConfig").doc("primary").set(validAdminPayout));
  await assertFails(unverifiedAdminDb.collection("adminPayoutConfig").doc("primary").set(validAdminPayout));
  await assertFails(regularUserDb.collection("checkoutConfig").doc("primary").set(validPublicCheckout));
  await assertFails(unauthDb.collection("checkoutConfig").doc("primary").set(validPublicCheckout));

  // Verified Google admin skolawa8@gmail.com CAN write and read both
  await assertSucceeds(adminDb.collection("adminPayoutConfig").doc("primary").set(validAdminPayout));
  await assertSucceeds(adminDb.collection("adminPayoutConfig").doc("primary").get());
  await assertSucceeds(adminDb.collection("checkoutConfig").doc("primary").set(validPublicCheckout));

  // Regular signed-in user CANNOT read private adminPayoutConfig, CAN read public checkoutConfig (get only, not list)
  await assertFails(regularUserDb.collection("adminPayoutConfig").doc("primary").get());
  await assertFails(unauthDb.collection("adminPayoutConfig").doc("primary").get());
  await assertSucceeds(regularUserDb.collection("checkoutConfig").doc("primary").get());
  await assertFails(regularUserDb.collection("checkoutConfig").get());
  await assertFails(unauthDb.collection("checkoutConfig").doc("primary").get());

  // Nobody can delete payout or checkout configs
  await assertFails(adminDb.collection("adminPayoutConfig").doc("primary").delete());
  await assertFails(adminDb.collection("checkoutConfig").doc("primary").delete());
});

test("Email automation audit logs (/users/{uid}/emailLogs) allow owner append/read and deny cross-user access or tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  const validLog = {
    userId: ALICE_UID,
    senderEmail: "cybersentry-it@outlook.com",
    recipientEmail: "alice@example.com",
    templateType: "invoice",
    language: "en",
    subject: "[CyberSentry] Tax Invoice INV-2026-1001 (19.99 USD)",
    status: "SENT_GRAPH",
    transport: "MICROSOFT_GRAPH",
    messageId: "cs-graph-123456",
    errorMessage: "",
    retryCount: 0,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("emailLogs").doc("eml_1").set(validLog));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("emailLogs").get());

  // Audit logs are immutable (no updates) and isolated from other users/unauthenticated
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("emailLogs").doc("eml_1").update({ status: "FAILED" }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("emailLogs").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("emailLogs").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("emailLogs").doc("eml_bad").set({
      ...validLog,
      templateType: "unknown_tpl",
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("emailLogs").doc("eml_sub_cred").set({
      ...validLog,
      recipientEmail: "member@example.com",
      templateType: "subaccount_credentials",
      subject: "Your Sub-Account Access Credentials — Linked to Alice Nowak",
    })
  );
});

test("Sub-Accounts (/users/{uid}/subAccounts) enforce strict owner isolation, 1-device limit, and reject plaintext password fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  const validSub = {
    mainAccountId: ALICE_UID,
    mainOwnerName: "Alice Nowak",
    mainOwnerEmail: "alice@example.com",
    fullName: "Jan Nowak",
    email: "jan.member@example.com",
    role: "MEMBER",
    status: "ACTIVE",
    passwordSalt: "a1b2c3d4e5f60718293a4b5c6d7e8f90",
    passwordHash: "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
    linkedDeviceId: "",
    linkedDeviceName: "",
    lastActiveLabel: "Never",
    emailDeliveryStatus: "SENT",
    inboxEmailAlertsEnabled: true,
    deviceLimit: 1,
    createdAt: now,
    updatedAt: now,
  };

  // Owner can create, read, update, and delete
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("subAccounts").doc("sub_jan").set(validSub));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("subAccounts").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subAccounts").doc("sub_jan").update({
      status: "SUSPENDED",
      linkedDeviceId: "",
      linkedDeviceName: "",
      emailDeliveryStatus: "COPIED_MANUALLY",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject plaintext password field or deviceLimit > 1
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("subAccounts").doc("sub_plain").set({
      ...validSub,
      plainPassword: "LeakPassword123!",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("subAccounts").doc("sub_multi").set({
      ...validSub,
      deviceLimit: 5,
    })
  );

  // Strict owner isolation: Bob and unauthenticated users cannot read or write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subAccounts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subAccounts").doc("sub_jan").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subAccounts").doc("sub_jan").delete());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("subAccounts").get());

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("subAccounts").doc("sub_jan").delete());
});

test("Sub-Account Member Inbox (/users/{uid}/memberMessages) enforces owner isolation and valid status transitions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  const validMsg = {
    mainAccountId: ALICE_UID,
    subAccountId: "sub_jan",
    subAccountName: "Jan Nowak",
    subAccountEmail: "jan.member@example.com",
    fromAdmin: false,
    senderName: "Jan Nowak",
    senderEmail: "jan.member@example.com",
    subject: "VPN access question",
    body: "Could you verify my VPN device profile?",
    status: "OPEN",
    unreadByAdmin: true,
    unreadByMember: false,
    timestampLabel: "2026-12-17 10:00",
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("memberMessages").doc("mmsg_1").set(validMsg));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("memberMessages").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("memberMessages").doc("mmsg_1").update({
      status: "RESOLVED",
      unreadByAdmin: false,
      unreadByMember: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid status or cross-user read/write denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("memberMessages").doc("mmsg_1").update({
      status: "INVALID_STATUS",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("memberMessages").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("memberMessages").get());
});

test("Email logs accept SENT_SMTP with SMTP_STARTTLS transport", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("emailLogs").doc("eml_smtp_1").set({
      userId: ALICE_UID,
      senderEmail: "cybersentry-it@outlook.com",
      recipientEmail: "alice@example.com",
      templateType: "verification",
      language: "pl",
      subject: "[CyberSentry] Kod weryfikacyjny",
      status: "SENT_SMTP",
      transport: "SMTP_STARTTLS",
      messageId: "cs-smtp-123456@cybersentry.syncpower.uk",
      errorMessage: "",
      retryCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Parental Control Policies (/users/{uid}/parentalPolicies) enforce owner isolation and valid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  const validPolicy = {
    userId: ALICE_UID,
    childName: "Zosia",
    deviceName: "Galaxy Tab A9",
    dailyLimitMinutes: 120,
    usedMinutesToday: 30,
    bedtimeEnabled: true,
    bedtimeStart: "21:30",
    bedtimeEnd: "07:00",
    webFilterLevel: "STRICT",
    blockedCategories: "ADULT,GAMBLING,GAMES",
    devicePaused: false,
    locationTrackingEnabled: true,
    safeZoneName: "Dom / Szkoła",
    safeZoneRadiusMeters: 500,
    lastLatitude: 52.2297,
    lastLongitude: 21.0122,
    lastLocationLabel: "Strefa bezpieczna • Dom",
    lastActivitySummary: "Nadzór aktywny • Filtr DNS STRICT",
    batteryPercent: 85,
    createdAt: now,
    updatedAt: now,
  };

  // Owner create, list, partial update, delete
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").doc("parent_1").set(validPolicy));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").doc("parent_1").update({
      devicePaused: true,
      dailyLimitMinutes: 90,
      webFilterLevel: "MODERATE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-range limits, bad webFilterLevel, or cross-user/unauth access
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").doc("parent_bad_limit").set({
      ...validPolicy,
      dailyLimitMinutes: 5000,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").doc("parent_bad_filter").set({
      ...validPolicy,
      webFilterLevel: "UNLIMITED",
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").doc("parent_1").update({
      devicePaused: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").get());

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("parentalPolicies").doc("parent_1").delete());
});





