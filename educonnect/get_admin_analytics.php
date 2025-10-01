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
    try {
        // Get total students
        $stmt = $conn->prepare("SELECT COUNT(*) as total_students FROM Students");
        $stmt->execute();
        $result = $stmt->get_result();
        $total_students = $result->fetch_assoc()['total_students'];
        $stmt->close();

        // Get total parents
        $stmt = $conn->prepare("SELECT COUNT(*) as total_parents FROM Parents");
        $stmt->execute();
        $result = $stmt->get_result();
        $total_parents = $result->fetch_assoc()['total_parents'];
        $stmt->close();

        // Get total courses
        $stmt = $conn->prepare("SELECT COUNT(*) as total_courses FROM Courses");
        $stmt->execute();
        $result = $stmt->get_result();
        $total_courses = $result->fetch_assoc()['total_courses'];
        $stmt->close();

        // Get total events
        $stmt = $conn->prepare("SELECT COUNT(*) as total_events FROM Events");
        $stmt->execute();
        $result = $stmt->get_result();
        $total_events = $result->fetch_assoc()['total_events'];
        $stmt->close();

        $analytics = [
            "total_students" => (int)$total_students,
            "total_parents" => (int)$total_parents,
            "total_courses" => (int)$total_courses,
            "total_events" => (int)$total_events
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
