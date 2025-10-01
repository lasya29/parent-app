<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

include 'db.php';

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

$postData = json_decode(file_get_contents("php://input"), true);

$response = ["status" => "error", "message" => "Invalid request"];

if ($_SERVER['REQUEST_METHOD'] === 'POST' && !empty($postData)) {
    $username = isset($postData['username']) ? trim($postData['username']) : '';
    $password = isset($postData['password']) ? trim($postData['password']) : '';

    if (empty($username) || empty($password)) {
        $response['message'] = "Please enter both username and password.";
        http_response_code(400);
        echo json_encode($response);
        exit();
    }

    // Fetch parent by username or email and check password
    $stmt = $conn->prepare("SELECT id, username, full_name, email, phone, address, relationship, password FROM Parents WHERE username = ? OR email = ?");
    $stmt->bind_param('ss', $username, $username);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows === 1) {
        $parent = $result->fetch_assoc();

        // Assuming password is hashed in DB with password()
        if (password_verify($password, $parent['password'])) {
            // Remove password in response
            unset($parent['password']);

            $response = [
                "status" => "success",
                "message" => "Login successful",
                "parent" => $parent
            ];
            http_response_code(200);
        } else {
            $response['message'] = "Invalid username or password.";
            http_response_code(401);
        }
    } else {
        $response['message'] = "Invalid username or password.";
        http_response_code(401);
    }
    $stmt->close();
    $conn->close();
    echo json_encode($response);
    exit();
}

http_response_code(405);
echo json_encode($response);
?>
