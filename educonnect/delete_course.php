<?php
// Start output buffering
ob_start();

// Set CORS and content-type headers
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, DELETE, OPTIONS");  // ✅ Added POST
header("Access-Control-Allow-Headers: Content-Type, Authorization");
header("Content-Type: application/json");

// Include database connection
include 'db.php';

// Handle preflight request for CORS
if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    ob_end_clean();
    exit();
}

// Get raw JSON input
$data = json_decode(file_get_contents("php://input"), true);

// Default response
$response = ["status" => "error", "message" => "Invalid request"];

// ✅ Accept both DELETE and POST methods
if (($_SERVER["REQUEST_METHOD"] === "DELETE" || $_SERVER["REQUEST_METHOD"] === "POST") && isset($data['id'])) {
    $course_id = intval($data['id']);

    if ($course_id <= 0) {
        $response = ["status" => "error", "message" => "Invalid course ID"];
        http_response_code(400);
    } else {
        try {
            // Check if course exists
            $check = $conn->prepare("SELECT id FROM Courses WHERE id = ?");
            $check->bind_param("i", $course_id);
            $check->execute();
            $check->store_result();

            if ($check->num_rows === 0) {
                $response = ["status" => "error", "message" => "Course not found"];
                http_response_code(404);
            } else {
                // Delete the course
                $stmt = $conn->prepare("DELETE FROM Courses WHERE id = ?");
                $stmt->bind_param("i", $course_id);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Course deleted successfully"];
                    http_response_code(200);
                } else {
                    $response = ["status" => "error", "message" => "Failed to delete course"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $check->close();
        } catch (Exception $e) {
            error_log("Delete course error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
} else {
    $response = ["status" => "error", "message" => "Method not allowed or missing ID"];
    http_response_code(400);
}

$conn->close();
ob_end_clean();
echo json_encode($response);
?>
