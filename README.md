# Yahoo Bandar

Native Android chat application project.

## Current preview

The app preview supports Persian and English with an in-app language toggle. The selected language changes visible labels and messages and switches layout direction between RTL (Persian) and LTR (English).

Current screens and UI:
- Registration form: username, email, password, password confirmation
- Separate six-digit email verification screen (UI preview only)
- Main messenger preview with conversations, friends, and rooms tabs
- Android notification channel and notification permission request entry point

Important: registration does not send or verify a real email yet. The PHP/MySQL API, SMTP credentials, one-time code generation/expiry, and server-side verification still need to be implemented. Push notifications are not connected to Firebase Cloud Messaging yet; the current code only prepares the Android notification channel and permission request.

## Brand assets

- SVG concept icon: [assets/yahoo-bandar-icon.svg](assets/yahoo-bandar-icon.svg)
- Android launcher icon: adaptive vector resources under `app/src/main/res/`
- The branding is an original purple chat-bubble design, not an official Yahoo! corporate logo.

## Planned architecture

- Android client: Kotlin + Jetpack Compose
- Backend: PHP API and MySQL on the hosting account
- Email verification: SMTP from the hosting email account (after confirming host settings)
- Push notifications: Firebase Cloud Messaging, pending setup and testing
- Real-time messaging: decide after checking hosting support for persistent WebSocket connections

## Development status

This is an early UI preview, not a complete or tested release. No APK has been built or verified yet. Chat, accounts, database, SMTP email delivery, and real push delivery are not connected.

## Important

The project name is provisional. Before public release, verify trademark and app-store naming requirements and avoid implying affiliation with Yahoo Inc.
