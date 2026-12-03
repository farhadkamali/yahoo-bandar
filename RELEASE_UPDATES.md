# Yahoo bandar — Android updates

## Stable app identity
The application ID is `ir.farhadkamali.yahoobandar`. Do not change it after the first release.

## Versioning
Initial configuration: `versionCode = 1`, `versionName = "1.0.0"`.
Before every published update, increase versionCode (2, 3, 4, ...) and update versionName. Never reuse or lower versionCode.

## Release signing key
Before the first public release, create one release keystore and keep a secure backup. Never commit the keystore or passwords to GitHub. Never replace the signing key after publishing.

Create a local `keystore.properties` file in the project root (ignored by Git):
```properties
storeFile=release-key.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=yahoobandar
keyPassword=YOUR_KEY_PASSWORD
```
Place `release-key.jks` in the project root, or set storeFile to its local path. Keep both files private and backed up. The Gradle release signing configuration is enabled only when this properties file exists; builds without it are not signed for final distribution.

## Data safety
Keep accounts, chats, friends and other shared data on the server. Use non-destructive database migrations. Migrate local preferences rather than clearing them during updates.

## Android update requirements
An update can install over an existing app only if the application ID and signing certificate match and the new versionCode is higher. The project is configured for a stable ID and versioning, but the release keystore must still be created and safely stored before the first release.
