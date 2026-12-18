// Offline scan queue: the scan itself runs locally (heuristic file checks) and
// needs no internet — protection works offline. The cloud ScanLog record is
// saved locally when the device is offline and synced once the connection returns.
const KEY = "cs_offline_scans";

function read() {
  try { return JSON.parse(localStorage.getItem(KEY) || "[]"); } catch (_) { return []; }
}

export function isOnline() {
  return typeof navigator !== "undefined" ? navigator.onLine : true;
}

export function offlineQueueCount() {
  return read().length;
}

export function queueOfflineScan(scanPayload) {
  const q = read();
  q.push({ ...scanPayload, queued_at: new Date().toISOString() });
  try { localStorage.setItem(KEY, JSON.stringify(q)); } catch (_) {}
}

// Flush queued scans to the backend. createScanLog(payload) should call
// base44.entities.ScanLog.create. Returns { synced, failed }.
export async function flushOfflineQueue(createScanLog) {
  const q = read();
  if (q.length === 0) return { synced: 0, failed: 0 };
  let synced = 0, failed = 0;
  const remaining = [];
  for (const item of q) {
    try {
      await createScanLog(item);
      synced++;
    } catch (e) {
      remaining.push(item);
      failed++;
    }
  }
  try { localStorage.setItem(KEY, JSON.stringify(remaining)); } catch (_) {}
  return { synced, failed };
}