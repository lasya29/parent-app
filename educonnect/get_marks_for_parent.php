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
        // Get marks for all students of this parent
        $stmt = $conn->prepare("
            SELECT 
                s.id as student_id,
                s.full_name as student_name,
                c.id as course_id,
                c.course_name,
                sc.marks_percentage
            FROM Students s
            INNER JOIN StudentParents sp ON s.id = sp.student_id
            INNER JOIN StudentCourses sc ON s.id = sc.student_id
            INNER JOIN Courses c ON sc.course_id = c.id
            WHERE sp.parent_id = ?
            ORDER BY s.full_name, c.course_name
        ");
        $stmt->bind_param("i", $parent_id);
        $stmt->execute();
        $result = $stmt->get_result();
        
        $marks = [];
        while ($row = $result->fetch_assoc()) {
            $marks[] = $row;
        }
        $stmt->close();

        $response = [
            "status" => "success",
            "marks" => $marks
        ];
        http_response_code(200);

    } catch (Exception $e) {
        $response = [
            "status" => "error", 
            "message" => "Database error: " . $e->getMessage()
        ];
        http_response_code(500);
    }

    $conn->close();
}

echo json_encode($response);
?>
