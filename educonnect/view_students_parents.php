<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit();
}

$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER["REQUEST_METHOD"] === "GET") {
    try {
        $sql = "SELECT 
                    s.id as student_id,
                    s.full_name as student_name,
                    s.email as student_email,
                    s.phone as student_phone,
                    s.dob as student_dob,
                    s.gender as student_gender,
                    p.id as parent_id,
                    p.username as parent_username,
                    p.full_name as parent_name,
                    p.email as parent_email,
                    p.phone as parent_phone,
                    p.address as parent_address,
                    p.relationship as parent_relationship
                FROM Students s
                INNER JOIN StudentParents sp ON s.id = sp.student_id
                INNER JOIN Parents p ON sp.parent_id = p.id
                ORDER BY s.full_name ASC";
        
        $result = $conn->query($sql);

        $data = [];

        if ($result->num_rows > 0) {
            while ($row = $result->fetch_assoc()) {
                $data[] = [
                    "student_id" => $row["student_id"],
                    "student_name" => $row["student_name"],
                    "student_email" => $row["student_email"],
                    "student_phone" => $row["student_phone"],
                    "student_dob" => $row["student_dob"],
                    "student_gender" => $row["student_gender"],
                    "parent_id" => $row["parent_id"],
                    "parent_username" => $row["parent_username"],
                    "parent_name" => $row["parent_name"],
                    "parent_email" => $row["parent_email"],
                    "parent_phone" => $row["parent_phone"],
                    "parent_address" => $row["parent_address"],
                    "parent_relationship" => $row["parent_relationship"]
                ];
            }

            $response = ["status" => "success", "data" => $data];
            http_response_code(200);
        } else {
            $response = ["status" => "success", "data" => [], "message" => "No students and parents found"];
            http_response_code(200);
        }
    } catch (Exception $e) {
        error_log("View students parents error: " . $e->getMessage());
        $response = ["status" => "error", "message" => "Server error occurred"];
        http_response_code(500);
    }
}

$conn->close();
echo json_encode($response);
?>
