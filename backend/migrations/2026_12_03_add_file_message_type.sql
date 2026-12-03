-- Run once in the Yahoo bandar database before enabling media uploads.
ALTER TABLE messages
MODIFY message_type ENUM('text','image','voice','sticker','file') NOT NULL DEFAULT 'text';
