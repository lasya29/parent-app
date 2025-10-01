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
        // Get parent information
        $stmt = $conn->prepare("SELECT * FROM Parents WHERE id = ?");
        $stmt->bind_param("i", $parent_id);
        $stmt->execute();
        $result = $stmt->get_result();
        $parent = $result->fetch_assoc();
        $stmt->close();

        if (!$parent) {
            $response = ["status" => "error", "message" => "Parent not found"];
            echo json_encode($response);
            exit();
        }

        // Get students for this parent
        $stmt = $conn->prepare("
            SELECT s.* 
            FROM Students s
            INNER JOIN StudentParents sp ON s.id = sp.student_id
            WHERE sp.parent_id = ?
        ");
        $stmt->bind_param("i", $parent_id);
        $stmt->execute();
        $result = $stmt->get_result();
        
        $students = [];
        while ($row = $result->fetch_assoc()) {
            // Format the data to match your Android model
            $students[] = [
                "id" => $row['id'],
                "full_name" => $row['full_name'],
                "email" => $row['email'],
                "phone" => $row['phone'],
                "date_of_birth" => $row['dob'],
                "gender" => $row['gender']
            ];
        }
        $stmt->close();

        $response = [
            "status" => "success",
            "message" => "Profile retrieved successfully",
            "parent" => $parent,
            "students" => $students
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
