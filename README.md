# Yahoo Bandar

Native Android messenger built with Kotlin and Jetpack Compose.

## Android app

- Persian and English interface with RTL/LTR switching.
- Registration, email-code verification, and login screens.
- Messenger sections for conversations, friends, groups, and public/private rooms.
- Private, group, and room message screens.
- Image/audio/document attachment selection and upload client.
- Emoji reactions in the private-chat composer.
- Purple chat identity and Android launcher artwork.

## Backend connection

The Android client currently targets:

`https://farhadkamalii.ir/api/`

The app expects PHP endpoints for authentication, conversations, friends, groups, rooms, and media uploads. Registration and email verification were configured on the hosting account and have been manually confirmed by the project owner.

**Important authentication requirement:** after a successful login, `login.php` must return a non-empty bearer token in JSON, for example:

```json
{
  "success": true,
  "message": "Login successful",
  "token": "RAW_RANDOM_SESSION_TOKEN"
}
```

The token must be a newly generated, unpredictable session token. The server should store only its SHA-256 hash in the sessions table and return the raw token once to the app. A response containing only `success` and `message` is not enough to open the authenticated messenger. The current Android build now reports this specific condition instead of displaying a misleading success state.

The PHP files deployed in the hosting account are not all mirrored in this repository. Therefore, a successful Android compilation does **not** prove that every server endpoint is deployed or compatible. Server-side integration and real-account tests remain required.

## Build

GitHub Actions builds a debug APK on pushes to `main`:

- Workflow: `.github/workflows/android-apk.yml`
- Artifact: `yahoo-bandar-debug-apk`

The debug APK is for testing. It is not a Play Store release build.

### Persistent signing for install-over updates

Android only accepts an update when the new APK has the same application ID, a higher version code, and the same signing certificate as the installed app. The CI workflow now increments `versionCode` automatically. It can build a consistently signed release APK when these GitHub Actions repository secrets are configured:

- `RELEASE_KEYSTORE_BASE64`: Base64-encoded private keystore file.
- `RELEASE_KEYSTORE_PASSWORD`: keystore password.
- `RELEASE_KEY_ALIAS`: signing key alias.
- `RELEASE_KEY_PASSWORD`: signing key password.

Keep the keystore and passwords private; never commit them to the repository or send them in chat. Without these secrets, CI falls back to a debug APK. Debug signing keys created on temporary CI runners are not stable between builds, so those APKs are not suitable for reliable install-over updates. Moving from the existing temporary debug-signed test APK to the first permanently signed release APK requires uninstalling the old test app once; after that, keep the same keystore for every update.

## Current limitations / release checklist

- Confirm `login.php` returns the bearer token described above.
- Test every API endpoint against the live MySQL schema.
- Implement authenticated/private media downloads; uploaded attachments must not be publicly readable by URL.
- Persist sessions securely and implement logout/session expiry and revocation.
- Configure and test Firebase Cloud Messaging before claiming push notifications.
- Add rate limiting, authorization checks, blocking enforcement, and server-side validation to all relevant endpoints.
- Use an original brand identity and review naming/trademark requirements before public release; this project is not affiliated with Yahoo Inc.

## Technology

- Android: Kotlin, Jetpack Compose, Material 3
- Backend: PHP and MySQL on the project owner's hosting account
- Email verification: SMTP through the hosting mailbox
