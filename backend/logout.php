<?php
declare(strict_types=1);

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function logoutRespond(bool $success, string $message, int $status = 200): void {
    http_response_code($status);
    echo json_encode(['success' => $success, 'message' => $message], JSON_UNESCAPED_UNICODE);
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header('Allow: POST');
    logoutRespond(false, 'Method not allowed', 405);
}

require_once __DIR__ . '/config.php';

$authorization = $_SERVER['HTTP_AUTHORIZATION'] ?? '';
if (!preg_match('/^Bearer\s+([a-f0-9]{64})$/i', trim($authorization), $matches)) {
    logoutRespond(false, 'Unauthorized', 401);
}

try {
    $tokenHash = hash('sha256', $matches[1]);
    $stmt = $pdo->prepare(
        'UPDATE user_sessions SET revoked_at = CURRENT_TIMESTAMP
         WHERE token_hash = ? AND revoked_at IS NULL'
    );
    $stmt->execute([$tokenHash]);

    // Idempotent response avoids exposing whether a token was previously valid.
    logoutRespond(true, 'Session revoked');
} catch (Throwable $e) {
    error_log('logout.php: ' . $e->getMessage());
    logoutRespond(false, 'Server error', 500);
}
