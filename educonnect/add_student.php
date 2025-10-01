<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit();
}

$data = json_decode(file_get_contents("php://input"), true);
$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER["REQUEST_METHOD"] === "POST" && is_array($data)) {
    $full_name = trim($data['full_name']);
    $email = trim($data['email']);
    $phone = trim($data['phone']);
    $dob = trim($data['dob']);
    $gender = trim($data['gender']);

    if (empty($full_name) || empty($email) || empty($phone) || empty($dob)) {
        $response = ["status" => "error", "message" => "All fields are required"];
        http_response_code(400);
    } else {
        try {
            $stmt = $conn->prepare("INSERT INTO Students (full_name, email, phone, dob, gender) VALUES (?, ?, ?, ?, ?)");
            $stmt->bind_param("sssss", $full_name, $email, $phone, $dob, $gender);

            if ($stmt->execute()) {
                $response = ["status" => "success", "message" => "Student added successfully"];
                http_response_code(201);
            } else {
                $response = ["status" => "error", "message" => "Failed to add student"];
                http_response_code(500);
            }
            $stmt->close();
        } catch (Exception $e) {
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
