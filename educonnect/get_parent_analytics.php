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
        // Get total students for this parent
        $stmt = $conn->prepare("
            SELECT COUNT(DISTINCT s.id) as total_students 
            FROM Students s 
            INNER JOIN StudentParents sp ON s.id = sp.student_id 
            WHERE sp.parent_id = ?
        ");
        $stmt->bind_param("i", $parent_id);
        $stmt->execute();
        $result = $stmt->get_result();
        $total_students = $result->fetch_assoc()['total_students'];
        $stmt->close();

        // Get upcoming events count - only by status (since you manage status manually)
        $stmt = $conn->prepare("
            SELECT COUNT(*) as upcoming_events 
            FROM Events 
            WHERE status = 'upcoming'
        ");
        $stmt->execute();
        $result = $stmt->get_result();
        $upcoming_events = $result->fetch_assoc()['upcoming_events'];
        $stmt->close();

        // Get total marks entries for all students of this parent
        $stmt = $conn->prepare("
            SELECT COUNT(*) as total_marks 
            FROM StudentCourses sc 
            INNER JOIN Students s ON sc.student_id = s.id 
            INNER JOIN StudentParents sp ON s.id = sp.student_id 
            WHERE sp.parent_id = ?
        ");
        $stmt->bind_param("i", $parent_id);
        $stmt->execute();
        $result = $stmt->get_result();
        $total_marks = $result->fetch_assoc()['total_marks'];
        $stmt->close();

        // Get average percentage for all students of this parent
        $stmt = $conn->prepare("
            SELECT AVG(sc.marks_percentage) as average_percentage 
            FROM StudentCourses sc 
            INNER JOIN Students s ON sc.student_id = s.id 
            INNER JOIN StudentParents sp ON s.id = sp.student_id 
            WHERE sp.parent_id = ?
        ");
        $stmt->bind_param("i", $parent_id);
        $stmt->execute();
        $result = $stmt->get_result();
        $average_result = $result->fetch_assoc();
        $average_percentage = $average_result['average_percentage'] ? round($average_result['average_percentage'], 1) : 0.0;
        $stmt->close();

        $analytics = [
            "total_students" => (int)$total_students,
            "upcoming_events" => (int)$upcoming_events, // This will return 2 based on your data
            "total_marks" => (int)$total_marks,
            "average_gpa" => (float)$average_percentage
        ];

        $response = [
            "status" => "success",
            "message" => "Analytics retrieved successfully",
            "analytics" => $analytics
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
