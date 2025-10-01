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
    $student_id = intval($data['student_id']);
    $course_id = intval($data['course_id']);

    if ($student_id <= 0 || $course_id <= 0) {
        $response = ["status" => "error", "message" => "Invalid student or course ID"];
        http_response_code(400);
    } else {
        try {
            // Check if assignment already exists
            $check = $conn->prepare("SELECT id FROM StudentCourses WHERE student_id = ? AND course_id = ?");
            $check->bind_param("ii", $student_id, $course_id);
            $check->execute();
            $check->store_result();

            if ($check->num_rows > 0) {
                $response = ["status" => "error", "message" => "Student is already assigned to this course"];
                http_response_code(409);
            } else {
                // Create the assignment
                $stmt = $conn->prepare("INSERT INTO StudentCourses (student_id, course_id) VALUES (?, ?)");
                $stmt->bind_param("ii", $student_id, $course_id);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Course assigned to student successfully"];
                    http_response_code(201);
                } else {
                    $response = ["status" => "error", "message" => "Failed to assign course to student"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $check->close();
        } catch (Exception $e) {
            error_log("Assign course error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
