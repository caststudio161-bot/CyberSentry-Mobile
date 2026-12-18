import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';

// Permanently deletes the calling app-user's login account (server-side,
// service role). The platform documents `base44.asServiceRole.entities.User.delete`
// as the real server-side deletion path for app users.
// `dry_run: true` verifies the path exists without deleting (used by tests).
export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });

    const deleter = base44.asServiceRole?.entities?.User?.delete;
    if (typeof deleter !== 'function') {
      return Response.json({ error: 'Account deletion path unavailable on this runtime', available: false }, { status: 501 });
    }

    const body = await req.json().catch(() => ({}));
    if (body?.dry_run) {
      return Response.json({ dryRun: true, available: true, userId: user.id });
    }

    await deleter(user.id);
    return Response.json({ deleted: true, userId: user.id });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}