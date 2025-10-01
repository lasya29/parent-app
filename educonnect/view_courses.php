<?php
// Start output buffering
ob_start();

// Set CORS and content-type headers
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

// Include database connection
include 'db.php';

// Handle preflight request for CORS
if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    ob_end_clean();
    exit();
}

// Initialize response
$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    try {
        $sql = "SELECT id, course_name, description, year FROM Courses ORDER BY year DESC, course_name ASC";
        $result = $conn->query($sql);

        $courses = [];

        if ($result->num_rows > 0) {
            while ($row = $result->fetch_assoc()) {
                $courses[] = [
                    "id" => $row["id"],
                    "course_name" => $row["course_name"],
                    "description" => $row["description"],
                    "year" => $row["year"]
                ];
            }

            $response = ["status" => "success", "courses" => $courses];
            http_response_code(200);
        } else {
            $response = ["status" => "success", "courses" => [], "message" => "No courses found"];
            http_response_code(200);
        }
    } catch (Exception $e) {
        error_log("View courses error: " . $e->getMessage());
        $response = ["status" => "error", "message" => "Server error occurred"];
        http_response_code(500);
    }
} else {
    http_response_code(405); // Method Not Allowed
}

$conn->close();
ob_end_clean();
echo json_encode($response);
?>
