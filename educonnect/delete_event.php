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
    $event_id = intval($data['id']);

    if ($event_id <= 0) {
        $response = ["status" => "error", "message" => "Invalid event ID"];
        http_response_code(400);
    } else {
        try {
            // Check if event exists
            $check = $conn->prepare("SELECT id FROM Events WHERE id = ?");
            $check->bind_param("i", $event_id);
            $check->execute();
            $check->store_result();

            if ($check->num_rows === 0) {
                $response = ["status" => "error", "message" => "Event not found"];
                http_response_code(404);
            } else {
                // Delete the event
                $stmt = $conn->prepare("DELETE FROM Events WHERE id = ?");
                $stmt->bind_param("i", $event_id);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Event deleted successfully"];
                    http_response_code(200);
                } else {
                    $response = ["status" => "error", "message" => "Failed to delete event"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $check->close();
        } catch (Exception $e) {
            error_log("Delete event error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occur      red"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
