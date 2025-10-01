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
        $sql = "SELECT id, full_name FROM Students ORDER BY full_name ASC";
        $result = $conn->query($sql);

        $students = [];

        if ($result->num_rows > 0) {
            while ($row = $result->fetch_assoc()) {
                $students[] = [
                    "id" => $row["id"],
                    "full_name" => $row["full_name"]
                ];
            }
        }

        $response = ["status" => "success", "students" => $students];
        http_response_code(200);
    } catch (Exception $e) {
        error_log("Get students error: " . $e->getMessage());
        $response = ["status" => "error", "message" => "Server error occurred"];
        http_response_code(500);
    }
}

$conn->close();
echo json_encode($response);
?>
