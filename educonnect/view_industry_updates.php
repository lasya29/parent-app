<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit();
}

$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    try {
        $sql = "SELECT id, title, content, image_url, created_at FROM IndustryUpdates ORDER BY created_at DESC";
        $result = $conn->query($sql);

        $updates = [];

        if ($result->num_rows > 0) {
            while ($row = $result->fetch_assoc()) {
                $updates[] = [
                    "id" => $row["id"],
                    "title" => $row["title"],
                    "content" => $row["content"],
                    "image_url" => $row["image_url"],
                    "created_at" => $row["created_at"]
                ];
            }

            $response = ["status" => "success", "updates" => $updates];
            http_response_code(200);
        } else {
            $response = ["status" => "success", "updates" => [], "message" => "No industry updates found"];
            http_response_code(200);
        }
    } catch (Exception $e) {
        error_log("View industry updates error: " . $e->getMessage());
        $response = ["status" => "error", "message" => "Server error occurred"];
        http_response_code(500);
    }
}

$conn->close();
echo json_encode($response);
?>
