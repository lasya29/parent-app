<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit();
}

$data = json_decode(file_get_contents("php://input"), true);
$response = ["status" => "error", "message" => "Invalid request"];

if (($_SERVER["REQUEST_METHOD"] === "DELETE" || $_SERVER["REQUEST_METHOD"] === "POST") && isset($data['id'])) {
    $update_id = intval($data['id']);

    if ($update_id <= 0) {
        $response = ["status" => "error", "message" => "Invalid update ID"];
        http_response_code(400);
    } else {
        try {
            // Check if update exists
            $check = $conn->prepare("SELECT id FROM IndustryUpdates WHERE id = ?");
            $check->bind_param("i", $update_id);
            $check->execute();
            $check->store_result();

            if ($check->num_rows === 0) {
                $response = ["status" => "error", "message" => "Industry update not found"];
                http_response_code(404);
            } else {
                // Delete the update
                $stmt = $conn->prepare("DELETE FROM IndustryUpdates WHERE id = ?");
                $stmt->bind_param("i", $update_id);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Industry update deleted successfully"];
                    http_response_code(200);
                } else {
                    $response = ["status" => "error", "message" => "Failed to delete industry update"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $check->close();
        } catch (Exception $e) {
            error_log("Delete industry update error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
