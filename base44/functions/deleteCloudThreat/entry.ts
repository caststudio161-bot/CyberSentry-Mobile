import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// Deletes a flagged file from the connected cloud provider (OneDrive or
// Google Drive) by its file id. Admin only. Used by the Cloud Protection
// panel's one-click "Usuń" action on each detected threat.

async function deleteOneDrive(accessToken, fileId) {
  const res = await fetch(`https://graph.microsoft.com/v1.0/me/drive/items/${encodeURIComponent(fileId)}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`OneDrive delete failed ${res.status}: ${text}`);
  }
  return true;
}

async function deleteGoogleDrive(accessToken, fileId) {
  const res = await fetch(`https://www.googleapis.com/drive/v3/files/${encodeURIComponent(fileId)}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Google Drive delete failed ${res.status}: ${text}`);
  }
  return true;
}

export default async function (req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });
    if (user.role !== 'admin') return Response.json({ error: 'Forbidden — admin only' }, { status: 403 });

    const body = await req.json().catch(() => ({}));
    const provider = body.provider;
    const fileId = body.file_id;
    if (!provider || !fileId) return Response.json({ error: 'provider and file_id are required' }, { status: 400 });

    const connKey = provider === 'one_drive' ? 'one_drive' : 'googledrive';
    const { accessToken } = await base44.asServiceRole.connectors.getConnection(connKey);

    if (provider === 'one_drive') await deleteOneDrive(accessToken, fileId);
    else await deleteGoogleDrive(accessToken, fileId);

    return Response.json({ deleted: true, provider, file_id: fileId });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}