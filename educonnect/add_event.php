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
    $description = trim($data['description']);
    $event_date = trim($data['event_date']);
    $event_time = trim($data['event_time']);
    $location = trim($data['location']);
    $image_url = trim($data['image_url']);
    $status = trim($data['status']);

    if (empty($title) || empty($description) || empty($event_date) || empty($event_time) || empty($location)) {
        $response = ["status" => "error", "message" => "All required fields must be filled"];
        http_response_code(400);
    } else {
        try {
            $stmt = $conn->prepare("INSERT INTO Events (title, description, event_date, event_time, location, image_url, status) VALUES (?, ?, ?, ?, ?, ?, ?)");
            $stmt->bind_param("sssssss", $title, $description, $event_date, $event_time, $location, $image_url, $status);

            if ($stmt->execute()) {
                $response = ["status" => "success", "message" => "Event added successfully"];
                http_response_code(201);
            } else {
                $response = ["status" => "error", "message" => "Failed to add event"];
                http_response_code(500);
            }
            $stmt->close();
        } catch (Exception $e) {
            error_log("Add event error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
