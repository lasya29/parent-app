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
        $stmt = $conn->prepare("
            SELECT 
                s.id,
                s.full_name,
                GROUP_CONCAT(
                    CONCAT(c.id, ':', c.course_name) 
                    ORDER BY c.course_name 
                    SEPARATOR ';'
                ) as courses
            FROM Students s
            LEFT JOIN StudentCourses sc ON s.id = sc.student_id
            LEFT JOIN Courses c ON sc.course_id = c.id
            GROUP BY s.id, s.full_name
            ORDER BY s.full_name
        ");
        
        $stmt->execute();
        $result = $stmt->get_result();
        
        $students = [];
        while ($row = $result->fetch_assoc()) {
            $courses = [];
            if ($row['courses']) {
                $courseData = explode(';', $row['courses']);
                foreach ($courseData as $course) {
                    $parts = explode(':', $course);
                    if (count($parts) == 2) {
                        $courses[] = [
                            'id' => (int)$parts[0],
                            'name' => $parts[1]
                        ];
                    }
                }
            }
            
            $students[] = [
                'id' => (int)$row['id'],
                'name' => $row['full_name'],
                'courses' => $courses
            ];
        }
        
        $response = [
            "status" => "success",
            "students" => $students
        ];
        
        $stmt->close();
        
    } catch (Exception $e) {
        $response = ["status" => "error", "message" => "Database error: " . $e->getMessage()];
    }
    
    $conn->close();
}

echo json_encode($response);
?>
