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
    $description = trim($data['description']);
    $event_date = trim($data['event_date']);
    $event_time = trim($data['event_time']);
    $location = trim($data['location']);
    $image_url = trim($data['image_url']);
    $status = trim($data['status']);

    if ($id <= 0) {
        $response = ["status" => "error", "message" => "Invalid event ID"];
        http_response_code(400);
    } elseif (empty($title) || empty($description) || empty($event_date) || empty($event_time) || empty($location)) {
        $response = ["status" => "error", "message" => "All required fields must be filled"];
        http_response_code(400);
    } else {
        try {
            // Check if event exists
            $check = $conn->prepare("SELECT id FROM Events WHERE id = ?");
            $check->bind_param("i", $id);
            $check->execute();
            $check->store_result();

            if ($check->num_rows === 0) {
                $response = ["status" => "error", "message" => "Event not found"];
                http_response_code(404);
            } else {
                // Update the event
                $stmt = $conn->prepare("UPDATE Events SET title = ?, description = ?, event_date = ?, event_time = ?, location = ?, image_url = ?, status = ? WHERE id = ?");
                $stmt->bind_param("sssssssi", $title, $description, $event_date, $event_time, $location, $image_url, $status, $id);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Event updated successfully"];
                    http_response_code(200);
                } else {
                    $response = ["status" => "error", "message" => "Failed to update event"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $check->close();
        } catch (Exception $e) {
            error_log("Edit event error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
