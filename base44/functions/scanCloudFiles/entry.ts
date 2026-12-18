import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';
import { scanFiles, severityCounts } from './util.ts';

// Cloud Protection scan — admin only. Lists files from the connected OneDrive
// and Google Drive (shared connectors, builder's account) and flags suspicious
// ones heuristically. Saves a CloudScanResult audit record and returns it.

async function listOneDrive(accessToken) {
  // Recent files across the whole drive (up to 500) — enough for a threat sweep
  // without recursing the entire folder tree.
  const res = await fetch('https://graph.microsoft.com/v1.0/me/drive/recent?$top=500', {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Graph recent failed ${res.status}: ${text}`);
  }
  const data = await res.json();
  return (data.value || []).map((f) => ({
    id: f.id,
    name: f.name,
    size: f.size || 0,
    mime: f.file?.mimeType || "",
    modified: f.lastModifiedDateTime || f.createdDateTime || "",
  }));
}

async function listGoogleDrive(accessToken) {
  const res = await fetch('https://www.googleapis.com/drive/v3/files?pageSize=500&fields=files(id,name,mimeType,size,modifiedTime)', {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Drive list failed ${res.status}: ${text}`);
  }
  const data = await res.json();
  return (data.files || []).map((f) => ({
    id: f.id,
    name: f.name,
    size: Number(f.size || 0),
    mime: f.mimeType || "",
    modified: f.modifiedTime || "",
  }));
}

export default async function(req) {
  const started = Date.now();
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });
    if (user.role !== 'admin') return Response.json({ error: 'Forbidden — admin only' }, { status: 403 });

    let oneDriveStatus = 'skipped';
    let googleStatus = 'skipped';
    let oneDriveFiles = [];
    let googleFiles = [];
    const errorNotes = [];

    // OneDrive
    try {
      const { accessToken: odToken } = await base44.asServiceRole.connectors.getConnection('one_drive');
      oneDriveFiles = await listOneDrive(odToken);
      oneDriveStatus = 'ok';
    } catch (e) {
      oneDriveStatus = 'error';
      errorNotes.push(`OneDrive: ${e.message}`);
    }

    // Google Drive — only `email` scope was granted at authorization, so listing
    // will fail with 401 until the account re-connects with drive.readonly.
    try {
      const { accessToken: gdToken } = await base44.asServiceRole.connectors.getConnection('googledrive');
      googleFiles = await listGoogleDrive(gdToken);
      googleStatus = 'ok';
    } catch (e) {
      const msg = String(e.message || '');
      googleStatus = msg.includes('401') || msg.includes('403') || msg.toLowerCase().includes('insufficient') ? 'needs_permission' : 'error';
      errorNotes.push(`Google Drive: ${msg}`);
    }

    const odThreats = scanFiles(oneDriveFiles, 'one_drive');
    const gdThreats = scanFiles(googleFiles, 'google_drive');
    const threats = [...odThreats, ...gdThreats];
    const counts = severityCounts(threats);

    const report = {
      provider: 'both',
      files_scanned: oneDriveFiles.length + googleFiles.length,
      threats_found: threats.length,
      high_severity: counts.high,
      medium_severity: counts.medium,
      low_severity: counts.low,
      threats: JSON.stringify(threats),
      one_drive_status: oneDriveStatus,
      google_drive_status: googleStatus,
      one_drive_files: oneDriveFiles.length,
      google_drive_files: googleFiles.length,
      error_note: errorNotes.join(' | ') || "",
      scanned_at: new Date().toISOString(),
      duration_ms: Date.now() - started,
    };

    const saved = await base44.asServiceRole.entities.CloudScanResult.create(report);

    return Response.json({ ...report, id: saved.id });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}