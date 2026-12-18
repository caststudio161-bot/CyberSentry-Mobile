# Security Policy

## Supported Versions

Use this section to tell people about which versions of your project are
currently being supported with security updates.

| Version | Supported          |
| ------- | ------------------ |
| 5.1.x   | :white_check_mark: |
| 5.0.x   | :x:                |
| 4.0.x   | :white_check_mark: |
| < 4.0   | :x:                |

## Reporting a Vulnerability

Use this section to tell people how to report a vulnerability.

Tell them where to go, how often they can expect to get an update on a
reported vulnerability, what to expect if the vulnerability is accepted or
declined, etc.
Security Policy 

This document outlines the security policies, supported releases, reporting procedures, and disclosure timelines for CyberSentry, engineered and maintained by SyncPower Dev&IT Solutions. CyberSentry provides unified desktop, mobile endpoint protection, and managed service network telemetry.

Supported Versions 

SyncPower Dev&IT Solutions maintains active security support for the current major release and the immediate prior LTS (Long-Term Support) branch across Desktop, Mobile (Android/iOS), and SERVICE Network daemon components.

Version BranchTarget PlatformSupport StatusMaintenance Lifecycle Stage CyberSentry 5.2.xDesktop (Windows/macOS/Linux), Mobile, Service Network:white_check_mark: SupportedActive Release (Full Security & Bug Fixes) CyberSentry 5.1.xDesktop, Mobile, Service Network:white_check_mark: SupportedMaintenance Mode (High/Critical Security Patches Only) CyberSentry 5.0.xAll Platforms:x: UnsupportedEnd of Life (EOL as of Q1 2025) CyberSentry 4.5.x LTSService Network Daemons / Enterprise Desktop:white_check_mark: SupportedExtended Security Support (Critical CVEs Only) CyberSentry < 4.5.0All Platforms:x: UnsupportedDeprecated / Unsupported 

Legacy installations running unsupported versions will not receive patches for newly discovered Common Vulnerabilities and Exposures (CVEs). We strongly urge operators to upgrade to the latest production release.

Reporting a Vulnerability 

The SyncPower Dev&IT Solutions security team values collaboration with the broader information security community. If you identify a security issue, misconfiguration, or vulnerability affecting CyberSentry or its connected service infrastructure, follow our coordinated disclosure policy.

Important: Do not file public GitHub issues, forum threads, or pull requests for suspected security flaws. All reports must be handled via our private disclosure channels.

Preferred Reporting Channels Primary Email: security@syncpower-solutions.com PGP Encryption: Encrypt sensitive report details using our Product Security Incident Response Team (PSIRT) PGP Key (Key ID: 0x9D4A7F11C82E64B0, available on public keyservers). Private Security Advisories: If reporting via our public repository host, submit via the GitHub Security Advisories tab using a private fork or submission form. Report Requirements 

To help us validate and triage the issue swiftly, ensure your submission includes:

Affected Surface: Target component (CyberSentry Desktop Client, Mobile Agent, or SERVICE Network Core Engine) alongside exact build/version numbers. Vulnerability Type: Classification based on CWE (e.g., Privilege Escalation, Remote Code Execution, Authentication Bypass, Memory Corruption). Step-by-Step Reproduction: A clear, deterministic attack scenario or non-destructive Proof of Concept (PoC). Impact Assessment: Expected blast radius, required privilege level, network proximity (local vs. remote), and potential for lateral movement. Mitigation Suggestions: Any temporary workarounds or patches identified during your research. Response Workflow and Expectations [Submission] ──> [24-48h: Acknowledgment] ──> [5-7 Days: Triage & CVSS] ──> [Patch & Verification] ──> [Coordinated Disclosure] 1. Initial Triage (Within 24 to 48 Hours) 

Upon receiving your advisory, a member of the SyncPower PSIRT will send an automated or direct receipt confirmation. A dedicated incident handler will be assigned to evaluate the reproducibility of the report.

2. Validation & Scoring (3 to 7 Business Days) 

Our team will verify the report against current production code bases:

Accepted Reports: We will determine the CVSS v3.1 base score, assign an internal ticket ID, and designate a target fix release cycle. Declined Reports: If the finding is deemed working as intended, out of scope (e.g., self-XSS, rate-limiting on non-sensitive endpoints), or duplicate, we will provide a technical justification. 3. Remediation Timelines 

Patches are prioritized strictly by CVSS severity ratings:

Critical (CVSS 9.0 - 10.0): Patch targeted within 72 hours; emergency hotfix deployed to active SERVICE Network nodes. High (CVSS 7.0 - 8.9): Patch developed and targeted for release within 14 calendar days. Medium / Low (CVSS < 7.0): Incorporated into the next scheduled minor update or maintenance release cycle (typically 30–45 days). Coordinated Disclosure Guidelines 

SyncPower Dev&IT Solutions adheres to a strict 90-day coordinated disclosure policy:

Mutual Confidentiality: We ask that researchers allow us reasonable time to remediate the vulnerability and update affected downstream networks before disclosing any details publicly. CVE Assignment: SyncPower coordinates with MITRE / designated CNAs to issue relevant CVE identifiers prior to public release. Credit & Recognition: Security researchers who discover novel issues and adhere to these guidelines will be credited in our published Release Notes and on our Security Hall of Fame, unless anonymity is explicitly requested. Scope and Safe Harbor In Scope CyberSentry Core Desktop Application (Windows, Linux, macOS) CyberSentry Mobile Endpoint Protection Engine (iOS, Android) CyberSentry SERVICE Network communication protocols, daemon APIs, and telemetry pipelines First-party cryptographic implementations and key management routines Out of Scope Denial of Service (DoS/DDoS) attacks against SyncPower infrastructure or customer endpoints Social engineering, phishing, or physical attacks against SyncPower Dev&IT Solutions employees or data centers Issues present solely in third-party dependencies without an actionable vector into CyberSentry Scenarios requiring root/jailbroken physical access to devices where OS-level protections have been intentionally dismantled by the user 

Safe Harbor Statement: Any activities conducted in accordance with this policy will be considered authorized conduct. SyncPower Dev&IT Solutions will not initiate legal action against researchers for accidental, good-faith violations during authorized vulnerability discovery.

