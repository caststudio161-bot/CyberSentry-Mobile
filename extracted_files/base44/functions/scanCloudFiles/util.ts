// Heuristic cloud-file threat scanner. Inspects file metadata (name, size,
// mime, modified) only — a web worker cannot run binary AV signatures, so we
// flag high-risk patterns: executable types, double extensions, macro docs,
// suspicious name+type combos, large archives, and ISO/img disk images.

const EXECUTABLE_EXT = [
  "exe", "scr", "bat", "cmd", "ps1", "vbs", "vbe", "js", "jse", "wsf",
  "wsh", "msi", "dll", "apk", "deb", "rpm", "sh", "com", "hta", "lnk",
  "iso", "img", "jar", "class", "app", "command", "workflow", "pkg",
];

const MACRO_DOC_EXT = ["docm", "xlsm", "pptm", "xlsb", "xlam", "xltx", "dotm"];

const ARCHIVE_EXT = ["zip", "rar", "7z", "tar", "gz", "bz2", "cab"];

const SUSPICIOUS_NAME_TOKENS = [
  "invoice", "faktur", "payment", "platba", "bank", "login", "password",
  "haslo", "crypto", "wallet", "token", "verify", "account", "secure",
  "document", "contract", "umowa", "wypłata", "wyplata", "refund",
  "tax", "podat", "salary", "wages",
];

function ext(name) {
  const i = String(name || "").lastIndexOf(".");
  return i >= 0 ? name.slice(i + 1).toLowerCase() : "";
}

function baseName(name) {
  const i = String(name || "").lastIndexOf(".");
  return i >= 0 ? name.slice(0, i) : String(name || "");
}

// Double-extension trick: "invoice.pdf.exe" → real ext is exe but a decoy pdf.
function hasDoubleExtension(name) {
  const base = baseName(name);
  return base.includes(".") && EXECUTABLE_EXT.includes(ext(name));
}

export function scanFile(file, provider) {
  const name = file.name || "";
  const e = ext(name);
  const size = file.size || 0;
  const mime = file.mime || "";
  const modified = file.modified || "";
  const reasons = [];

  if (EXECUTABLE_EXT.includes(e)) {
    reasons.push(`Executable file type (.${e})`);
  }
  if (hasDoubleExtension(name)) {
    reasons.push("Double extension — likely disguised executable");
  }
  if (MACRO_DOC_EXT.includes(e)) {
    reasons.push(`Macro-enabled Office document (.${e}) can run code on open`);
  }
  if (e === "iso" || e === "img") {
    reasons.push("Disk image — can bypass email/AV filters and auto-run");
  }
  // Suspicious name + executable combo
  const lower = name.toLowerCase();
  if (SUSPICIOUS_NAME_TOKENS.some((t) => lower.includes(t))) {
    if (EXECUTABLE_EXT.includes(e) || ARCHIVE_EXT.includes(e) || MACRO_DOC_EXT.includes(e)) {
      reasons.push("Social-engineering filename paired with a risky file type");
    }
  }
  // Large archive (potential packed malware)
  if (ARCHIVE_EXT.includes(e) && size > 100 * 1024 * 1024) {
    reasons.push(`Large archive (${Math.round(size / 1048576)} MB) — common malware packer`);
  }
  // Very large executable
  if (EXECUTABLE_EXT.includes(e) && size > 50 * 1024 * 1024) {
    reasons.push(`Unusually large executable (${Math.round(size / 1048576)} MB)`);
  }
  // HTA / LNK scripts regardless of size
  if (e === "hta") reasons.push("HTML Application — runs as local script");
  if (e === "lnk") reasons.push("Shortcut file — can launch hidden payloads");

  if (reasons.length === 0) return null;

  let severity = "low";
  if (EXECUTABLE_EXT.includes(e) || hasDoubleExtension(name) || e === "iso" || e === "img") severity = "high";
  else if (MACRO_DOC_EXT.includes(e) || ARCHIVE_EXT.includes(e)) severity = "medium";

  let threatType = "Suspicious.File";
  if (hasDoubleExtension(name)) threatType = "Trojan.Disguised";
  else if (MACRO_DOC_EXT.includes(e)) threatType = "Macro.Malware";
  else if (e === "iso" || e === "img") threatType = "Payload.DiskImage";
  else if (ARCHIVE_EXT.includes(e)) threatType = "Packed.Archive";
  else if (EXECUTABLE_EXT.includes(e)) threatType = "Executable.Suspicious";

  return {
    id: file.id || "",
    name,
    provider,
    size,
    mime,
    modified,
    threat_type: threatType,
    severity,
    reason: reasons.join(" · "),
  };
}

export function scanFiles(files, provider) {
  const threats = [];
  for (const f of files) {
    const t = scanFile(f, provider);
    if (t) threats.push(t);
  }
  return threats;
}

export function severityCounts(threats) {
  return {
    high: threats.filter((t) => t.severity === "high").length,
    medium: threats.filter((t) => t.severity === "medium").length,
    low: threats.filter((t) => t.severity === "low").length,
  };
}