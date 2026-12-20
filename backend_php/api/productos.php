<?php
header("Content-Type: application/json; charset=utf-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(204);
    exit;
}

if ($_SERVER["REQUEST_METHOD"] !== "GET") {
    http_response_code(405);
    echo json_encode(["error" => "Método no permitido"]);
    exit;
}

require_once __DIR__ . "/../config/database.php";

try {
    $stmt = $pdo->query(
        "SELECT id, nombre, descripcion, categoria, precio,
                stock, imagen_url
         FROM productos
         WHERE activo = 1
         ORDER BY nombre ASC"
    );

    echo json_encode(
        ["productos" => $stmt->fetchAll()],
        JSON_UNESCAPED_UNICODE
    );
} catch (PDOException $e) {
    error_log($e->getMessage());
    http_response_code(500);
    echo json_encode(["error" => "No se pudieron obtener los productos"]);
}