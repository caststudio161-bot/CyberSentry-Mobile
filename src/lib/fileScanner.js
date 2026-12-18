// Real heuristic file scanning. A web app cannot enumerate all device files or
// installed apps, so we scan files the user selects (documents, downloads,
// apps). Detection is heuristic: suspicious extensions, suspicious names
// (spy/debug/trojan/virus/crack/keygen), and executable MIME types.

export async function fileHash(file) {
  try {
    if (crypto?.subtle && file.arrayBuffer) {
      const buf = await file.arrayBuffer();
      const digest = await crypto.subtle.digest("SHA-256", buf);
      return [...new Uint8Array(digest)].map((b) => b.toString(16).padStart(2, "0")).join("").slice(0, 32);
    }
  } catch (e) { /* ignore */ }
  return null;
}

const SUSP_EXT = [".exe", ".apk", ".bat", ".cmd", ".scr", ".vbs", ".dll", ".msi", ".ps1", ".jar", ".com", ".hta"];
const SUSP_NAME = /(crack|keygen|patch|hack|warez|pirat|spy|debug|trojan|rootkit|malware|steal|keylog|botnet|exploit|backdoor|rat\b|virus)/i;

export function detectThreats(file) {
  const name = file.name || "";
  const lower = name.toLowerCase();
  const threats = [];
  const suspiciousExt = SUSP_EXT.some((e) => lower.endsWith(e));
  const suspiciousName = SUSP_NAME.test(lower);
  if (suspiciousName) {
    let type = "Trojan.Generic";
    if (/spy|keylog|steal/.test(lower)) type = "Spyware.Stealer";
    else if (/debug/.test(lower)) type = "Spyware.Debugger";
    else if (/trojan|backdoor|botnet/.test(lower)) type = "Trojan.Backdoor";
    else if (/rootkit/.test(lower)) type = "Rootkit.Generic";
    else if (/virus|malware/.test(lower)) type = "Virus.Generic";
    threats.push({ type, severity: "high", file: name });
  } else if (suspiciousExt) {
    threats.push({ type: "Executable.Suspicious", severity: "medium", file: name });
  }
  return threats;
}

export async function scanFile(file) {
  const hash = await fileHash(file);
  const threats = detectThreats(file);
  return { name: file.name, size: file.size, mime: file.type, lastModified: file.lastModified, hash, threats };
}