# Security, Licensing, and Firebase Architecture

## 1. Single-Use License Protection
- **Client Side**: Computes `SHA-256(license_key)` on device and invokes Firebase Cloud Function `redeemLicense`.
- **Server Side**: Cloud Function checks Firestore `licenses/{sha256Hash}` inside an atomic transaction:
  1. Validates status is `UNUSED`.
  2. Atomically marks status as `REDEEMED`.
  3. Binds the license to `deviceId` and `workspaceId`.
  4. Subsequent redemption attempts on other devices are blocked at the server level.

### Security Note on Open-Source Repositories
> **IMPORTANT SECURITY CAVEAT**:
> In a public open-source repository, compiled client code (Java/APK) can be decompiled or modified by determined forks to bypass client-side checks.
> To enforce true commercial licensing:
> - **Never** hardcode secret license keys, verification logic, or LLM API keys in Java, XML, or BuildConfig.
> - **Keep Firebase Cloud Functions and Firestore Rules private** and enforce server-side validation.
> - Enable **Firebase App Check** with **Play Integrity API** so that only genuine, signed builds of your app can talk to your Firebase backend.

## 2. "Moji" AI Assistant Security
- AI requests are routed via server proxy (`mojiProxy` Cloud Function).
- LLM API keys (OpenAI / Gemini) are stored in server environment variables (`functions.config().llm.key`), never in the Android APK.
- The client falls back to local intelligent rule-based responses if offline.

## 3. Firebase Firestore Security Rules (`firestore.rules`)
- Multi-business tenant isolation: `/workspaces/{workspaceId}/...` readable/writable only by authenticated members of `{workspaceId}`.
- License collection `/licenses/{hash}` is strictly protected from direct client writes.

## 4. Manual Firebase & Play Console Setup Steps
1. Place your `google-services.json` in `app/google-services.json`.
2. Deploy Firestore Rules: `firebase deploy --only firestore:rules`.
3. Deploy Cloud Functions: `firebase deploy --only functions`.
4. Enable Firebase App Check with Play Integrity provider in Firebase Console.
