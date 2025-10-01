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
    
    // Extract data
    $student_id = intval($data['student_id']);
    $student_name = trim($data['student_name']);
    $student_email = trim($data['student_email']);
    $student_phone = trim($data['student_phone']);
    $student_dob = trim($data['student_dob']);
    $student_gender = trim($data['student_gender']);
    
    $parent_id = intval($data['parent_id']);
    $parent_username = trim($data['parent_username']);
    $parent_name = trim($data['parent_name']);
    $parent_email = trim($data['parent_email']);
    $parent_phone = trim($data['parent_phone']);
    $parent_address = trim($data['parent_address']);
    $parent_relationship = trim($data['parent_relationship']);

    // Validate required fields
    if ($student_id <= 0 || $parent_id <= 0 || empty($student_name) || empty($student_email) || 
        empty($parent_username) || empty($parent_name) || empty($parent_email)) {
        $response = ["status" => "error", "message" => "All required fields must be filled"];
        http_response_code(400);
    } else {
        
        // Start transaction
        $conn->begin_transaction();
        
        try {
            // Update student
            $stmt_student = $conn->prepare("UPDATE Students SET full_name = ?, email = ?, phone = ?, dob = ?, gender = ? WHERE id = ?");
            $stmt_student->bind_param("sssssi", $student_name, $student_email, $student_phone, $student_dob, $student_gender, $student_id);
            
            if (!$stmt_student->execute()) {
                throw new Exception("Failed to update student");
            }
            $stmt_student->close();
            
            // Update parent
            $stmt_parent = $conn->prepare("UPDATE Parents SET username = ?, full_name = ?, email = ?, phone = ?, address = ?, relationship = ? WHERE id = ?");
            $stmt_parent->bind_param("ssssssi", $parent_username, $parent_name, $parent_email, $parent_phone, $parent_address, $parent_relationship, $parent_id);
            
            if (!$stmt_parent->execute()) {
                throw new Exception("Failed to update parent");
            }
            $stmt_parent->close();
            
            // Commit transaction
            $conn->commit();
            
            $response = ["status" => "success", "message" => "Student and Parent updated successfully"];
            http_response_code(200);
            
        } catch (Exception $e) {
            // Rollback transaction on error
            $conn->rollback();
            error_log("Edit student-parent error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
