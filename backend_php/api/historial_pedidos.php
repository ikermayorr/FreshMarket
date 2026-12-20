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
        "SELECT p.id, p.cliente_nombre, p.direccion, p.notas,
                p.base_imponible, p.iva, p.total, p.fecha_pedido,
                COALESCE(SUM(lp.cantidad), 0) AS numero_articulos
         FROM pedidos p
         LEFT JOIN lineas_pedido lp ON lp.pedido_id = p.id
         GROUP BY p.id
         ORDER BY p.fecha_pedido DESC"
    );

    echo json_encode(
        ["pedidos" => $stmt->fetchAll()],
        JSON_UNESCAPED_UNICODE
    );
} catch (PDOException $e) {
    error_log($e->getMessage());
    http_response_code(500);
    echo json_encode(["error" => "No se pudo obtener el historial"]);
}