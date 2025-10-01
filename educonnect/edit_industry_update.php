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
    $id = intval($data['id']);
    $title = trim($data['title']);
    $content = trim($data['content']);
    $image_url = trim($data['image_url']);

    if ($id <= 0) {
        $response = ["status" => "error", "message" => "Invalid update ID"];
        http_response_code(400);
    } elseif (empty($title) || empty($content)) {
        $response = ["status" => "error", "message" => "Title and content are required"];
        http_response_code(400);
    } else {
        try {
            // Check if update exists
            $check = $conn->prepare("SELECT id FROM IndustryUpdates WHERE id = ?");
            $check->bind_param("i", $id);
            $check->execute();
            $check->store_result();

            if ($check->num_rows === 0) {
                $response = ["status" => "error", "message" => "Industry update not found"];
                http_response_code(404);
            } else {
                // Update the industry update
                $stmt = $conn->prepare("UPDATE IndustryUpdates SET title = ?, content = ?, image_url = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?");
                $stmt->bind_param("sssi", $title, $content, $image_url, $id);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Industry update updated successfully"];
                    http_response_code(200);
                } else {
                    $response = ["status" => "error", "message" => "Failed to update industry update"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $check->close();
        } catch (Exception $e) {
            error_log("Edit industry update error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
