# Yahoo Bandar

Android chat application project.

## Brand asset

- App icon: [assets/yahoo-bandar-icon.svg](assets/yahoo-bandar-icon.svg)
- The icon is an original purple chat-bubble design for this project; it is not an official Yahoo! corporate logo.

## Product direction

- Platform: native Android
- UI direction: classic messenger-inspired interface with an independent visual identity
- Authentication: username and password
- Messaging: public rooms, private rooms, and one-to-one chats
- Planned social features: friends, groups, stickers, voice messages, search, and notifications
- Planned administration: moderation tools, reports, and account controls

## Planned architecture

- Android client: Kotlin + Jetpack Compose
- Backend: PHP API and MySQL on the hosting account
- Real-time messaging: to be selected after checking hosting support for persistent WebSocket connections
- Push notifications: to be evaluated during implementation

## Repository layout (planned)

```
android/          Android application
backend/          PHP API and server-side code
database/         Database schema and migrations
assets/           App branding and design assets
docs/             Architecture and setup notes
```

## Development status

Project setup and initial branding asset. Application code and backend will be added in stages.

## Important

The project name is provisional. Before public release, verify trademark and app-store naming requirements and avoid implying affiliation with Yahoo Inc.
