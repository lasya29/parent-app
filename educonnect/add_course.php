<?php
// Start output buffering
ob_start();

// Set CORS and content-type headers
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

// Include database connection
include 'db.php';

// Handle preflight request for CORS
if ($_SERVER["REQUEST_METHOD"] == "OPTIONS") {
    http_response_code(200);
    ob_end_clean();
    exit();
}

// Get raw JSON input
$data = json_decode(file_get_contents("php://input"), true);

// Initialize default response
$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER["REQUEST_METHOD"] === "POST" && is_array($data)) {
    $course_name = isset($data['course_name']) ? trim($data['course_name']) : '';
    $description = isset($data['description']) ? trim($data['description']) : '';
    $year = isset($data['year']) ? intval($data['year']) : 0;

    // Validate input
    if (empty($course_name) || $year <= 0) {
        $response = ["status" => "error", "message" => "Course name and valid year are required"];
        http_response_code(400);
    } else {
        try {
            // Check if the course already exists
            $checkQuery = $conn->prepare("SELECT id FROM Courses WHERE course_name = ? AND year = ?");
            $checkQuery->bind_param("si", $course_name, $year);
            $checkQuery->execute();
            $checkQuery->store_result();

            if ($checkQuery->num_rows > 0) {
                $response = ["status" => "error", "message" => "Course already exists for this year"];
                http_response_code(409);
            } else {
                // Insert new course
                $stmt = $conn->prepare("INSERT INTO Courses (course_name, description, year) VALUES (?, ?, ?)");
                $stmt->bind_param("ssi", $course_name, $description, $year);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Course added successfully"];
                    http_response_code(201);
                } else {
                    $response = ["status" => "error", "message" => "Failed to add course"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $checkQuery->close();
        } catch (Exception $e) {
            error_log("Add course error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
} else {
    $response = ["status" => "error", "message" => "Invalid request method or data"];
    http_response_code(400);
}

$conn->close();
ob_end_clean();
echo json_encode($response);
?>
