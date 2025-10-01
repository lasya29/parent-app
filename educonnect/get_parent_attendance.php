<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $parent_id = isset($_GET['parent_id']) ? $_GET['parent_id'] : '';
    
    if (empty($parent_id)) {
        $response = ["status" => "error", "message" => "Parent ID is required"];
        echo json_encode($response);
        exit();
    }
    
    try {
        $stmt = $conn->prepare("
            SELECT 
                s.id as student_id,
                s.full_name as student_name,
                COUNT(*) AS total_days,
                SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present_days,
                SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent_days,
                ROUND((SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) / COUNT(*)) * 100, 2) AS attendance_percentage
            FROM Students s
            JOIN StudentParents sp ON s.id = sp.student_id
            JOIN Attendance a ON s.id = a.student_id
            WHERE sp.parent_id = ?
            GROUP BY s.id, s.full_name
            ORDER BY s.full_name
        ");
        
        $stmt->bind_param("i", $parent_id);
        $stmt->execute();
        $result = $stmt->get_result();
        
        $attendance_data = [];
        while ($row = $result->fetch_assoc()) {
            $attendance_data[] = [
                'student_id' => (int)$row['student_id'],
                'student_name' => $row['student_name'],
                'total_days' => (int)$row['total_days'],
                'present_days' => (int)$row['present_days'],
                'absent_days' => (int)$row['absent_days'],
                'attendance_percentage' => (float)$row['attendance_percentage']
            ];
        }
        
        $response = [
            "status" => "success",
            "attendance" => $attendance_data
        ];
        
        $stmt->close();
        
    } catch (Exception $e) {
        $response = ["status" => "error", "message" => "Database error: " . $e->getMessage()];
    }
    
    $conn->close();
}

echo json_encode($response);
?>
