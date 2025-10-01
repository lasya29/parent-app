<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $input = json_decode(file_get_contents('php://input'), true);
    
    $student_id = isset($input['student_id']) ? $input['student_id'] : '';
    $course_id = isset($input['course_id']) ? $input['course_id'] : null;
    $attendance_date = isset($input['attendance_date']) ? $input['attendance_date'] : '';
    $status = isset($input['status']) ? $input['status'] : '';
    
    if (empty($student_id) || empty($attendance_date) || empty($status)) {
        $response = ["status" => "error", "message" => "Required fields missing"];
        echo json_encode($response);
        exit();
    }
    
    try {
        // Check if attendance already exists for this specific student, course, and date combination
        $checkQuery = "SELECT id FROM Attendance WHERE student_id = ? AND attendance_date = ?";
        $params = [$student_id, $attendance_date];
        $types = "is";
        
        if ($course_id !== null) {
            $checkQuery .= " AND course_id = ?";
            $params[] = $course_id;
            $types .= "i";
        } else {
            $checkQuery .= " AND course_id IS NULL";
        }
        
        $checkStmt = $conn->prepare($checkQuery);
        $checkStmt->bind_param($types, ...$params);
        $checkStmt->execute();
        $result = $checkStmt->get_result();
        
        if ($result->num_rows > 0) {
            // Update existing attendance for this specific course
            $updateQuery = "UPDATE Attendance SET status = ?, marked_at = CURRENT_TIMESTAMP WHERE student_id = ? AND attendance_date = ?";
            $updateParams = [$status, $student_id, $attendance_date];
            $updateTypes = "sis";
            
            if ($course_id !== null) {
                $updateQuery .= " AND course_id = ?";
                $updateParams[] = $course_id;
                $updateTypes .= "i";
            } else {
                $updateQuery .= " AND course_id IS NULL";
            }
            
            $updateStmt = $conn->prepare($updateQuery);
            $updateStmt->bind_param($updateTypes, ...$updateParams);
            
            if ($updateStmt->execute()) {
                $response = ["status" => "success", "message" => "Attendance updated successfully"];
            } else {
                $response = ["status" => "error", "message" => "Failed to update attendance"];
            }
            $updateStmt->close();
        } else {
            // Insert new attendance record
            $insertStmt = $conn->prepare("
                INSERT INTO Attendance (student_id, course_id, attendance_date, status) 
                VALUES (?, ?, ?, ?)
            ");
            $insertStmt->bind_param("iiss", $student_id, $course_id, $attendance_date, $status);
            
            if ($insertStmt->execute()) {
                $response = ["status" => "success", "message" => "Attendance added successfully"];
            } else {
                $response = ["status" => "error", "message" => "Failed to add attendance"];
            }
            $insertStmt->close();
        }
        
        $checkStmt->close();
        
    } catch (Exception $e) {
        $response = ["status" => "error", "message" => "Database error: " . $e->getMessage()];
    }
    
    $conn->close();
}

echo json_encode($response);
?>
