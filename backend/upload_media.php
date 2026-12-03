<?php
declare(strict_types=1);

header('Content-Type: application/json; charset=utf-8');
require_once __DIR__ . '/config.php';
require_once __DIR__ . '/block_check.php';

function uploadRespond(bool $success, string $message, int $status = 200, array $extra = []): void {
    http_response_code($status);
    echo json_encode(array_merge(['success' => $success, 'message' => $message], $extra), JSON_UNESCAPED_UNICODE);
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') uploadRespond(false, 'Method not allowed', 405);
$auth = $_SERVER['HTTP_AUTHORIZATION'] ?? '';
if (!preg_match('/Bearer\\s+([a-f0-9]{64})/i', $auth, $matches)) uploadRespond(false, 'Unauthorized', 401);
$tokenHash = hash('sha256', $matches[1]);

try {
    $stmt = $pdo->prepare('SELECT user_id FROM user_sessions WHERE token_hash = ? AND revoked_at IS NULL LIMIT 1');
    $stmt->execute([$tokenHash]);
    $userId = (int)($stmt->fetchColumn() ?: 0);
    if ($userId < 1) uploadRespond(false, 'Invalid session', 401);

    $conversationId = filter_input(INPUT_POST, 'conversation_id', FILTER_VALIDATE_INT);
    if (!$conversationId || $conversationId < 1) uploadRespond(false, 'Invalid conversation', 400);
    $stmt = $pdo->prepare('SELECT c.type FROM conversations c INNER JOIN conversation_members cm ON cm.conversation_id = c.id WHERE c.id = ? AND cm.user_id = ? LIMIT 1');
    $stmt->execute([$conversationId, $userId]);
    $conversationType = $stmt->fetchColumn();
    if (!$conversationType) uploadRespond(false, 'Conversation not found', 404);

    if ($conversationType === 'direct') {
        $stmt = $pdo->prepare('SELECT user_id FROM conversation_members WHERE conversation_id = ? AND user_id <> ? LIMIT 1');
        $stmt->execute([$conversationId, $userId]);
        $otherId = (int)($stmt->fetchColumn() ?: 0);
        if ($otherId > 0 && isUserBlocked($pdo, $userId, $otherId)) uploadRespond(false, 'Messaging is unavailable', 403);
    }

    if (!isset($_FILES['file']) || !is_uploaded_file($_FILES['file']['tmp_name'])) uploadRespond(false, 'No file uploaded', 400);
    $file = $_FILES['file'];
    if (($file['error'] ?? UPLOAD_ERR_NO_FILE) !== UPLOAD_ERR_OK) uploadRespond(false, 'Upload failed', 400);
    if ((int)$file['size'] < 1 || (int)$file['size'] > 10 * 1024 * 1024) uploadRespond(false, 'File must be 10 MB or smaller', 413);

    $mime = (new finfo(FILEINFO_MIME_TYPE))->file($file['tmp_name']) ?: '';
    $allowed = [
        'image/jpeg' => ['jpg', 'image'],
        'image/png' => ['png', 'image'],
        'image/webp' => ['webp', 'image'],
        'image/gif' => ['gif', 'image'],
        'audio/mpeg' => ['mp3', 'voice'],
        'audio/mp4' => ['m4a', 'voice'],
        'audio/aac' => ['aac', 'voice'],
        'audio/ogg' => ['ogg', 'voice'],
        'audio/wav' => ['wav', 'voice'],
        'application/pdf' => ['pdf', 'file'],
        'text/plain' => ['txt', 'file'],
        'application/msword' => ['doc', 'file'],
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document' => ['docx', 'file']
    ];
    if (!isset($allowed[$mime])) uploadRespond(false, 'Unsupported file type', 415);
    [$extension, $messageType] = $allowed[$mime];

    $directory = __DIR__ . '/uploads/chat';
    if (!is_dir($directory) && !mkdir($directory, 0755, true) && !is_dir($directory)) {
        uploadRespond(false, 'Upload folder could not be created', 500);
    }
    $filename = bin2hex(random_bytes(24)) . '.' . $extension;
    $relativePath = 'uploads/chat/' . $filename;
    if (!move_uploaded_file($file['tmp_name'], $directory . '/' . $filename)) uploadRespond(false, 'Could not save uploaded file', 500);

    try {
        $stmt = $pdo->prepare('INSERT INTO messages (conversation_id, sender_id, message_type, body) VALUES (?, ?, ?, ?)');
        $stmt->execute([$conversationId, $userId, $messageType, $relativePath]);
        uploadRespond(true, 'Media sent successfully', 201, [
            'message_id' => (int)$pdo->lastInsertId(),
            'message_type' => $messageType,
            'file_path' => $relativePath
        ]);
    } catch (Throwable $e) {
        @unlink($directory . '/' . $filename);
        throw $e;
    }
} catch (Throwable $e) {
    error_log('upload_media.php: ' . $e->getMessage());
    uploadRespond(false, 'Server error', 500);
}
