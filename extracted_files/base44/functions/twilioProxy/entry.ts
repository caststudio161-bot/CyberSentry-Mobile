import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';
import twilio from 'npm:twilio@6.1.1';

// Koszt usługi w kredytach
const COSTS = {
  sendSms: 1,
  initiateCall: 5 // per minute (symulowane)
};

export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });

    const profiles = await base44.entities.UserProfile.filter({ email: user.email });
    const profile = profiles[0];
    if (!profile) return Response.json({ error: 'Profile not found' }, { status: 404 });

    const body = await req.json();
    const { action, to, body: messageBody, twimlUrl } = body;
    
    const cost = COSTS[action] || 10;
    if ((profile.mobile_credits || 0) < cost) {
      return Response.json({ error: 'Insufficient credits' }, { status: 402 });
    }

    const accountSid = Deno.env.get('TWILIO_ACCOUNT_SID');
    const authToken = Deno.env.get('TWILIO_AUTH_TOKEN');
    const fromNumber = Deno.env.get('TWILIO_PHONE_NUMBER');

    if (!accountSid || !authToken || !fromNumber) {
      return Response.json({ error: 'Twilio not configured' }, { status: 500 });
    }

    const client = twilio(accountSid, authToken);
    let result;

    if (action === 'sendSms') {
      result = await client.messages.create({ body: messageBody, from: fromNumber, to });
    } else if (action === 'initiateCall') {
      result = await client.calls.create({ url: twimlUrl, to, from: fromNumber });
    } else {
      return Response.json({ error: 'Invalid action' }, { status: 400 });
    }

    // Deduct credits and log transaction in SQL database
    const newBalance = (profile.mobile_credits || 0) - cost;
    
    // Note: The following calls now interact with the Cloud SQL database 
    // via the Base44 abstracted ORM layer.
    await base44.asServiceRole.entities.UserProfile.update(profile.id, { mobile_credits: newBalance });
    await base44.asServiceRole.entities.WalletTransaction.create({
      profile_id: profile.id,
      type: 'telecom_service',
      amount: -cost,
      balance_after: newBalance,
      description: `Action: ${action}, To: ${to}`,
      reference: result.sid
    });

    return Response.json({ success: true, sid: result.sid, newBalance });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}
