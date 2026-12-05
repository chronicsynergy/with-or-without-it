# Privacy Policy — WITH_OR_WITHOUT_IT

**Effective Date:** `2026-12-04`
**Developer:** `chronicsynergy` (Google Play Personal Developer Account)
**Repository / Contact:** `https://github.com/chronicsynergy/with-or-without-it`

---

## 1. Zero Access to Sensitive Device Hardware & Personal Data

`WITH_OR_WITHOUT_IT` requests **zero** permissions for and does **not** access, collect, or transmit:
- Camera, microphone, or audio recordings;
- Photos, media library, or external device storage files;
- Contacts, call logs, SMS messages, or phone identifiers;
- Precise or approximate device location (`GPS`, Wi-Fi, or cell-tower location).

---

## 2. Local On-Device Storage (`AtomicFile` & `AndroidKeyStore`)

- **Game Progress & ARG State:** Saved locally on-device in private app storage as JSON via `androidx.core.util.AtomicFile` (`ArgPersistenceRepository`). This data never leaves your device.
- **Optional Power-User API Key Override (`"SIM & Network"`):** If you voluntarily enter a custom API key in `"SIM & Network"`, it is encrypted locally using hardware-backed `AndroidKeyStore` (`AES/GCM/NoPadding`, `256`-bit key, fresh `12`-byte random IV per write) and is sent solely to your chosen API endpoint when you submit a terminal prompt.

---

## 3. Cloud AI Inference & Attestation (`Firebase AI Logic` + `App Check`)

- **Default Zero-Key Cloud Path (`SYS.MIRROR`):** Terminal prompts are sent over HTTPS (`NET_CAPABILITY_INTERNET` + `NET_CAPABILITY_VALIDATED`) through **Google Firebase AI Logic** protected by **Firebase App Check (`Play Integrity`)** for device/app integrity attestation, replay protection, per-user rate limits, and spend caps.
- **Third-Party Processing:** Requests routed through Firebase AI Logic and Google Play Integrity are subject to Google's Firebase and Google Play Privacy Policies.

---

## 4. Anonymized AI Output Reporting (`ai_reports`)

- **In-App Moderation Hook:** `SYS.MIRROR` provides a `[ REPORT AI ]` action (and `/report` terminal command) to flag undesirable AI-generated responses for Google Play Generative AI compliance.
- **Write-Only Anonymized Records:** Submitting a report writes an anonymized record (reported prompt/response snippet, timestamp, and app version) to a write-only **Cloud Firestore** `ai_reports` collection. Reports contain **no** name, email address, account ID, or device identifier, and cannot be read back by other users.

---

## 5. Data Deletion

- Uninstalling `WITH_OR_WITHOUT_IT` (or clearing app data in Android Settings) permanently deletes all local `AtomicFile` saves and any `AndroidKeyStore`-encrypted custom key on your device.
