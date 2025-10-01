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
    $username = trim($data['username']);
    $password = trim($data['password']);
    $full_name = trim($data['full_name']);
    $email = trim($data['email']);
    $phone = trim($data['phone']);
    $address = trim($data['address']);
    $relationship = trim($data['relationship']);

    if (empty($username) || empty($password) || empty($full_name) || empty($email) || empty($phone)) {
        $response = ["status" => "error", "message" => "All required fields must be filled"];
        http_response_code(400);
    } else {
        try {
            // Check if username exists
            $check = $conn->prepare("SELECT id FROM Parents WHERE username = ?");
            $check->bind_param("s", $username);
            $check->execute();
            $check->store_result();

            if ($check->num_rows > 0) {
                $response = ["status" => "error", "message" => "Username already exists"];
                http_response_code(409);
            } else {
                // Hash password for security
                $hashed_password = password_hash($password, PASSWORD_DEFAULT);
                
                $stmt = $conn->prepare("INSERT INTO Parents (username, password, full_name, email, phone, address, relationship) VALUES (?, ?, ?, ?, ?, ?, ?)");
                $stmt->bind_param("sssssss", $username, $hashed_password, $full_name, $email, $phone, $address, $relationship);

                if ($stmt->execute()) {
                    $response = ["status" => "success", "message" => "Parent added successfully"];
                    http_response_code(201);
                } else {
                    $response = ["status" => "error", "message" => "Failed to add parent"];
                    http_response_code(500);
                }
                $stmt->close();
            }
            $check->close();
        } catch (Exception $e) {
            $response = ["status" => "error", "message" => "Server error occurred"];
            http_response_code(500);
        }
    }
}

$conn->close();
echo json_encode($response);
?>
