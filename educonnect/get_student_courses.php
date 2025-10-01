<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';
$student_id = intval($_GET['student_id'] ?? 0);
$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER["REQUEST_METHOD"] === "GET" && $student_id > 0) {
    $sql = "SELECT sc.id, sc.student_id, sc.course_id, c.course_name, sc.marks_percentage
            FROM StudentCourses sc
            INNER JOIN Courses c ON sc.course_id = c.id
            WHERE sc.student_id = ? 
            ORDER BY c.course_name ASC";
    $stmt = $conn->prepare($sql);
    $stmt->bind_param("i", $student_id);
    $stmt->execute();
    $result = $stmt->get_result();
    $student_courses = [];
    while ($row = $result->fetch_assoc()) {
        $student_courses[] = $row;
    }
    $response = ["status" => "success", "student_courses" => $student_courses];
    http_response_code(200);
    $stmt->close();
}
echo json_encode($response);
?>
