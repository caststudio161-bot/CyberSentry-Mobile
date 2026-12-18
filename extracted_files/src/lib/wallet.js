// Frontend wallet helper — grants the universal £10 welcome bonus once per account.
export async function ensureWelcomeBonus(base44, profile) {
  if (!profile?.id) return profile;
  try {
    const res = await base44.functions.invoke("grantWelcomeBonus", { profile_id: profile.id });
    const data = res?.data;
    if (data?.granted) {
      return { ...profile, mobile_credits: data.balance };
    }
    if (data && typeof data.balance === "number" && data.balance !== profile.mobile_credits) {
      return { ...profile, mobile_credits: data.balance };
    }
  } catch (e) {
    /* non-fatal */
  }
  return profile;
}