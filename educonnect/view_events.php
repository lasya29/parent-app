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
        $sql = "SELECT id, title, description, event_date, event_time, location, image_url, status FROM Events ORDER BY event_date DESC, event_time DESC";
        $result = $conn->query($sql);

        $events = [];

        if ($result->num_rows > 0) {
            while ($row = $result->fetch_assoc()) {
                $events[] = [
                    "id" => $row["id"],
                    "title" => $row["title"],
                    "description" => $row["description"],
                    "event_date" => $row["event_date"],
                    "event_time" => $row["event_time"],
                    "location" => $row["location"],
                    "image_url" => $row["image_url"],
                    "status" => $row["status"]
                ];
            }

            $response = ["status" => "success", "events" => $events];
            http_response_code(200);
        } else {
            $response = ["status" => "success", "events" => [], "message" => "No events found"];
            http_response_code(200);
        }
    } catch (Exception $e) {
        error_log("View events error: " . $e->getMessage());
        $response = ["status" => "error", "message" => "Server error occurred"];
        http_response_code(500);
    }
}

$conn->close();
echo json_encode($response);
?>
