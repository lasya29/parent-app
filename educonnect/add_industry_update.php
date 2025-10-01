<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit();
}

$data = json_decode(file_get_contents("php://input"), true);
$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER["REQUEST_METHOD"] === "POST" && is_array($data)) {
    $title = trim($data['title']);
    $content = trim($data['content']);
    $image_url = trim($data['image_url']);

    if (empty($title) || empty($content)) {
        $response = ["status" => "error", "message" => "Title and content are required"];
        http_response_code(400);
    } else {
        try {
            $stmt = $conn->prepare("INSERT INTO IndustryUpdates (title, content, image_url) VALUES (?, ?, ?)");
            $stmt->bind_param("sss", $title, $content, $image_url);

            if ($stmt->execute()) {
                $response = ["status" => "success", "message" => "Industry update added successfully"];
                http_response_code(201);
            } else {
                $response = ["status" => "error", "message" => "Failed to add industry update"];
                http_response_code(500);
            }
            $stmt->close();
        } catch (Exception $e) {
            error_log("Add industry update error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
