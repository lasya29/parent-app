<?php
$host = "localhost";
$user = "root";
$pass = "";
$dbname = "educonnect";
$port = 3306; // Specify the port

$conn = new mysqli($host, $user, $pass, $dbname, $port);

if ($conn->connect_error) {
    die("Database connection failed: " . $conn->connect_error);
} else {
  // echo "Database connected successfully!";
}
?>