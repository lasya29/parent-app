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
    $student_id = intval($data['id']);

    if ($student_id <= 0) {
        $response = ["status" => "error", "message" => "Invalid student ID"];
        http_response_code(400);
    } else {
        
        // Start transaction
        $conn->begin_transaction();
        
        try {
            // Get parent ID from StudentParents table
            $parent_query = $conn->prepare("SELECT parent_id FROM StudentParents WHERE student_id = ?");
            $parent_query->bind_param("i", $student_id);
            $parent_query->execute();
            $parent_result = $parent_query->get_result();
            
            if ($parent_result->num_rows === 0) {
                $response = ["status" => "error", "message" => "Student not found"];
                http_response_code(404);
            } else {
                $parent_row = $parent_result->fetch_assoc();
                $parent_id = $parent_row['parent_id'];
                
                // Delete from StudentParents (junction table) first
                $stmt_junction = $conn->prepare("DELETE FROM StudentParents WHERE student_id = ?");
                $stmt_junction->bind_param("i", $student_id);
                
                if (!$stmt_junction->execute()) {
                    throw new Exception("Failed to delete student-parent relationship");
                }
                $stmt_junction->close();
                
                // Delete student
                $stmt_student = $conn->prepare("DELETE FROM Students WHERE id = ?");
                $stmt_student->bind_param("i", $student_id);
                
                if (!$stmt_student->execute()) {
                    throw new Exception("Failed to delete student");
                }
                $stmt_student->close();
                
                // Delete parent
                $stmt_parent = $conn->prepare("DELETE FROM Parents WHERE id = ?");
                $stmt_parent->bind_param("i", $parent_id);
                
                if (!$stmt_parent->execute()) {
                    throw new Exception("Failed to delete parent");
                }
                $stmt_parent->close();
                
                // Commit transaction
                $conn->commit();
                
                $response = ["status" => "success", "message" => "Student and Parent deleted successfully"];
                http_response_code(200);
            }
            $parent_query->close();
            
        } catch (Exception $e) {
            // Rollback transaction on error
            $conn->rollback();
            error_log("Delete student-parent error: " . $e->getMessage());
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
