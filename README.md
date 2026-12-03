# Yahoo Bandar

Native Android chat application project.

## Brand assets

- SVG concept icon: [assets/yahoo-bandar-icon.svg](assets/yahoo-bandar-icon.svg)
- Android launcher icon: adaptive vector resources under `app/src/main/res/`
- The branding is an original purple chat-bubble design, not an official Yahoo! corporate logo.

## Product direction

- Native Android app using Kotlin and Jetpack Compose
- Classic messenger-inspired interface with an independent visual identity
- Username and password authentication (backend connection not added yet)
- Planned messaging: public rooms, private rooms, and one-to-one chats
- Planned social features: friends, groups, stickers, voice messages, search, and notifications
- Planned administration: moderation tools, reports, and account controls

## Planned architecture

- Android client: Kotlin + Jetpack Compose
- Backend: PHP API and MySQL on the hosting account
- Real-time messaging: decide after checking hosting support for persistent WebSocket connections
- Push notifications: evaluate during implementation

## Repository layout

- `app/`: Android application
- `assets/`: branding assets
- `backend/`: planned PHP API
- `database/`: planned database schema and migrations
- `docs/`: planned architecture and setup notes

## Development status

Initial Android project scaffold and launcher icon are committed. The current screen is a UI starting point only; login, messaging, database, and backend services are not connected yet.

## Important

The project name is provisional. Before public release, verify trademark and app-store naming requirements and avoid implying affiliation with Yahoo Inc.
