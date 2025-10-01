<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $stmt = $conn->prepare("SELECT * FROM IndustryUpdates ORDER BY created_at DESC");
    $stmt->execute();
    $result = $stmt->get_result();

    $updates = [];
    while ($row = $result->fetch_assoc()) {
        $updates[] = $row;
    }

    $response = [       
        "status" => "success",  
        "updates" => $updates
    ];
    http_response_code(200);

    $stmt->close();
    $conn->close();
}

echo json_encode($response);
?>
