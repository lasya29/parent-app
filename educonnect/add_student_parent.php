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
    
    // Extract student data
    $student = $data['student'];
    $student_name = trim($student['full_name']);
    $student_email = trim($student['email']);
    $student_phone = trim($student['phone']);
    $student_dob = trim($student['dob']);
    $student_gender = trim($student['gender']);

    // Extract parent data
    $parent = $data['parent'];
    $parent_username = trim($parent['username']);
    $parent_password = trim($parent['password']);
    $parent_name = trim($parent['full_name']);
    $parent_email = trim($parent['email']);
    $parent_phone = trim($parent['phone']);
    $parent_address = trim($parent['address']);
    $parent_relationship = trim($parent['relationship']);

    // Validate required fields
    if (empty($student_name) || empty($student_email) || empty($student_phone) || empty($student_dob) ||
        empty($parent_username) || empty($parent_password) || empty($parent_name) || empty($parent_email) || empty($parent_phone)) {
        $response = ["status" => "error", "message" => "All required fields must be filled"];
        http_response_code(400);
    } else {
        
        // Start transaction
        $conn->begin_transaction();
        
        try {
            // Check if parent username already exists
            $check = $conn->prepare("SELECT id FROM Parents WHERE username = ?");
            $check->bind_param("s", $parent_username);
            $check->execute();
            $check->store_result();

            if ($check->num_rows > 0) {
                $response = ["status" => "error", "message" => "Parent username already exists"];
                http_response_code(409);
                $check->close();
            } else {
                $check->close();
                
                // Insert student
                $stmt_student = $conn->prepare("INSERT INTO Students (full_name, email, phone, dob, gender) VALUES (?, ?, ?, ?, ?)");
                $stmt_student->bind_param("sssss", $student_name, $student_email, $student_phone, $student_dob, $student_gender);
                
                if (!$stmt_student->execute()) {
                    throw new Exception("Failed to insert student");
                }
                
                $student_id = $conn->insert_id;
                $stmt_student->close();
                
                // Insert parent (hash password for security)
                $hashed_password = password_hash($parent_password, PASSWORD_DEFAULT);
                $stmt_parent = $conn->prepare("INSERT INTO Parents (username, password, full_name, email, phone, address, relationship) VALUES (?, ?, ?, ?, ?, ?, ?)");
                $stmt_parent->bind_param("sssssss", $parent_username, $hashed_password, $parent_name, $parent_email, $parent_phone, $parent_address, $parent_relationship);
                
                if (!$stmt_parent->execute()) {
                    throw new Exception("Failed to insert parent");
                }
                
                $parent_id = $conn->insert_id;
                $stmt_parent->close();
                
                // Link student and parent in StudentParents table
                $stmt_link = $conn->prepare("INSERT INTO StudentParents (student_id, parent_id) VALUES (?, ?)");
                $stmt_link->bind_param("ii", $student_id, $parent_id);
                
                if (!$stmt_link->execute()) {
                    throw new Exception("Failed to link student and parent");
                }
                
                $stmt_link->close();
                
                // Commit transaction
                $conn->commit();
                
                $response = ["status" => "success", "message" => "Student and Parent added successfully and linked together"];
                http_response_code(201);
            }
            
        } catch (Exception $e) {
            // Rollback transaction on error
            $conn->rollback();
            error_log("Add student-parent error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred: " . $e->getMessage()];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
