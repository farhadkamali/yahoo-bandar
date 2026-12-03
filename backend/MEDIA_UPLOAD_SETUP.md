# Media upload setup

This is the server-side prerequisite for image, audio, and document attachments.

## Deploy files to Upweb

1. Upload `backend/upload_media.php` to `public_html/api/upload_media.php`.
2. Create `public_html/api/uploads/chat/`.
3. Upload `backend/uploads/chat/.htaccess` into that folder as `.htaccess`.
4. Keep the existing `config.php` and `block_check.php` in `public_html/api/`. Do not replace them with repository copies or put database passwords in GitHub.

## Database migration

Run the SQL in `backend/migrations/2026_12_03_add_file_message_type.sql` once in the Yahoo bandar database. It adds the `file` message type required for document attachments.

## Upload rules

- Maximum file size: 10 MB.
- Supported images: JPEG, PNG, WebP, GIF.
- Supported audio: MP3, M4A, AAC, OGG, WAV.
- Supported documents: PDF, TXT, DOC, DOCX.
- The API requires a valid bearer session and conversation membership.
- Direct conversations also check the existing user-block rule.
- The upload directory disables PHP-like script execution and directory listing.

The hosting account's PHP `upload_max_filesize` and `post_max_size` must both allow at least 10 MB (preferably 12 MB or more). The PHP Fileinfo extension must be enabled.

## Current app status

The Android app now has an attachment picker in private, group, and room chats and sends selected files to `upload_media.php`. Audio selection is supported as an audio attachment; in-app voice recording and rich image/audio previews are not implemented yet. Do not treat media upload as ready until the server files and SQL migration are deployed and tested.
