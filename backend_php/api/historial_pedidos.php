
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

    // Obtener todos los pedidos
    $stmt = $pdo->query(
        "SELECT p.id, p.cliente_nombre, p.direccion, p.notas,
                p.base_imponible, p.iva, p.total, p.fecha_pedido,
                COALESCE(SUM(lp.cantidad), 0) AS numero_articulos
         FROM pedidos p
         LEFT JOIN lineas_pedido lp ON lp.pedido_id = p.id
         GROUP BY p.id
         ORDER BY p.fecha_pedido DESC"
    );

    $pedidos = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // Preparar consulta para obtener los productos de cada pedido
    $stmtLineas = $pdo->prepare(
        "SELECT producto_id, nombre_producto,
                precio_unitario, cantidad, subtotal
         FROM lineas_pedido
         WHERE pedido_id = ?"
    );

    // Añadir los productos a cada pedido
    foreach ($pedidos as &$pedido) {

        $stmtLineas->execute([$pedido["id"]]);

        $items = $stmtLineas->fetchAll(PDO::FETCH_ASSOC);

        foreach ($items as &$item) {
            $item["producto_id"] = (int)$item["producto_id"];
            $item["cantidad"] = (int)$item["cantidad"];
            $item["precio_unitario"] = (float)$item["precio_unitario"];
            $item["subtotal"] = (float)$item["subtotal"];
        }
        unset($item);

        $pedido["items"] = $items;

        $pedido["id"] = (int)$pedido["id"];
        $pedido["numero_articulos"] = (int)$pedido["numero_articulos"];
        $pedido["base_imponible"] = (float)$pedido["base_imponible"];
        $pedido["iva"] = (float)$pedido["iva"];
        $pedido["total"] = (float)$pedido["total"];
    }
    unset($pedido);

    echo json_encode(
        ["pedidos" => $pedidos],
        JSON_UNESCAPED_UNICODE
    );

} catch (PDOException $e) {

    error_log($e->getMessage());

    http_response_code(500);

    echo json_encode([
        "error" => "No se pudo obtener el historial"
    ]);
}
