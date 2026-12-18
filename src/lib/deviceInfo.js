// Real device info detection from the browser/navigator. No fake or simulated
// values — every field is read from a real API or marked unavailable.
export function detectDeviceInfo() {
  const ua = navigator.userAgent;
  let manufacturer = "Unknown";
  if (/iPhone|iPad|iPod|Macintosh/.test(ua)) manufacturer = "Apple";
  else if (/Android/.test(ua)) {
    const m = /;\s*([^;)]+?)\s+Build/.exec(ua);
    manufacturer = m ? (m[1].split(/\s+/)[0] || "Android") : "Android";
  } else if (/Windows/.test(ua)) manufacturer = "Microsoft";
  else if (/CrOS/.test(ua)) manufacturer = "Google";
  else if (/Linux/.test(ua)) manufacturer = "Linux";
  const modelMatch = /Android.*?;\s*([^)]+?)\s+Build/.exec(ua);
  const model = (modelMatch?.[1]) || (/\(([^)]+)\)/.exec(ua)?.[1]?.split(";")[0]) || navigator.userAgentData?.platform || "Web Device";
  const os_version = navigator.userAgentData?.platform || navigator.platform || "unknown";
  const cores = navigator.hardwareConcurrency || 0;
  const mem = navigator.deviceMemory ? `${navigator.deviceMemory} GB` : "n/a";
  const processor = `${cores || "?"} cores · ${mem}`;
  const screen = `${window.screen.width}×${window.screen.height} · ${window.devicePixelRatio || 1}x`;
  return { model: String(model).trim(), manufacturer, os_version, processor, screen, cores, memory: mem };
}