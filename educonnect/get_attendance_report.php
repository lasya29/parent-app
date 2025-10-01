<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json");

// Include DB connection
include 'db.php';

$student_id = isset($_GET['student_id']) ? intval($_GET['student_id']) : 0;
$course_id = isset($_GET['course_id']) ? intval($_GET['course_id']) : null;

if (!$student_id) {
    echo json_encode(['status' => 'error', 'message' => 'student_id is required']);
    exit;
}

// 1. Summary with unique attendance per day
$summary_sql = "
    SELECT 
        COUNT(*) AS total_days,
        SUM(CASE WHEN day_status = 'Present' THEN 1 ELSE 0 END) AS present_days,
        SUM(CASE WHEN day_status = 'Absent' THEN 1 ELSE 0 END) AS absent_days
    FROM (
        SELECT attendance_date,
            CASE 
                WHEN SUM(CASE WHEN status = 'Absent' THEN 1 ELSE 0 END) > 0 THEN 'Absent'
                ELSE 'Present'
            END AS day_status
        FROM Attendance
        WHERE student_id = ?
        GROUP BY attendance_date
    ) AS daily_status
";

$stmt = $conn->prepare($summary_sql);
$stmt->bind_param("i", $student_id);
$stmt->execute();
$summary_result = $stmt->get_result();
$summary_data = $summary_result->fetch_assoc();

// Get student name
$name_sql = "SELECT full_name FROM Students WHERE id = ?";
$name_stmt = $conn->prepare($name_sql);
$name_stmt->bind_param("i", $student_id);
$name_stmt->execute();
$name_result = $name_stmt->get_result();
$student_name = $name_result->fetch_assoc()['full_name'] ?? '';

// 2. Detailed records
$records_sql = "
    SELECT 
        A.attendance_date AS date,
        A.status,
        C.course_name
    FROM Attendance A
    LEFT JOIN Courses C ON A.course_id = C.id
    WHERE A.student_id = ?
    ORDER BY A.attendance_date DESC
";

$records_stmt = $conn->prepare($records_sql);
$records_stmt->bind_param("i", $student_id);
$records_stmt->execute();
$records_result = $records_stmt->get_result();

$records = [];
while ($row = $records_result->fetch_assoc()) {
    $records[] = [
        'date' => $row['date'],
        'status' => $row['status'],
        'course_name' => $row['course_name']
    ];
}

// Prepare response
$response = [
    'status' => 'success',
    'summary' => [
        'full_name' => $student_name,
        'total_days' => (int)$summary_data['total_days'],
        'present_days' => (int)$summary_data['present_days'],
        'absent_days' => (int)$summary_data['absent_days'],
        'attendance_percentage' => $summary_data['total_days'] > 0 
            ? round(($summary_data['present_days'] / $summary_data['total_days']) * 100, 2) 
            : 0
    ],
    'records' => $records
];

echo json_encode($response);
?>
