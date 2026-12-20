<?php
header("Content-Type: application/json; charset=utf-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(204);
    exit;
}

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode(["error" => "Método no permitido"]);
    exit;
}

require_once __DIR__ . "/../config/database.php";

$data = json_decode(file_get_contents("php://input"), true);

$nombre = trim($data["cliente_nombre"] ?? "");
$direccion = trim($data["direccion"] ?? "");
$notas = trim($data["notas"] ?? "");
$items = $data["items"] ?? [];

if ($nombre === "" || $direccion === "" || !is_array($items) || count($items) === 0) {
    http_response_code(400);
    echo json_encode(["error" => "Faltan datos del pedido"]);
    exit;
}

try {
    $pdo->beginTransaction();

    $base = 0;
    $lineas = [];

    foreach ($items as $item) {
        $productoId = filter_var($item["producto_id"] ?? null, FILTER_VALIDATE_INT);
        $cantidad = filter_var($item["cantidad"] ?? null, FILTER_VALIDATE_INT);

        if (!$productoId || !$cantidad || $cantidad < 1) {
            throw new InvalidArgumentException("Producto o cantidad no válidos");
        }

        $stmt = $pdo->prepare(
            "SELECT id, nombre, precio, stock
             FROM productos
             WHERE id = ? AND activo = 1
             FOR UPDATE"
        );
        $stmt->execute([$productoId]);
        $producto = $stmt->fetch();

        if (!$producto) {
            throw new InvalidArgumentException("Producto no encontrado: " . $productoId);
        }

        if ($producto["stock"] < $cantidad) {
            throw new InvalidArgumentException("Stock insuficiente para " . $producto["nombre"]);
        }

        $precio = (float)$producto["precio"];
        $subtotal = round($precio * $cantidad, 2);
        $base += $subtotal;

        $lineas[] = [
            "producto_id" => $productoId,
            "nombre" => $producto["nombre"],
            "precio" => $precio,
            "cantidad" => $cantidad,
            "subtotal" => $subtotal
        ];
    }

    $base = round($base, 2);
    $iva = round($base * 0.10, 2);
    $total = round($base + $iva, 2);

    $stmt = $pdo->prepare(
        "INSERT INTO pedidos
         (cliente_nombre, direccion, notas, base_imponible, iva, total)
         VALUES (?, ?, ?, ?, ?, ?)"
    );
    $stmt->execute([$nombre, $direccion, $notas, $base, $iva, $total]);

    $pedidoId = (int)$pdo->lastInsertId();

    $insertLinea = $pdo->prepare(
        "INSERT INTO lineas_pedido
         (pedido_id, producto_id, nombre_producto, precio_unitario, cantidad, subtotal)
         VALUES (?, ?, ?, ?, ?, ?)"
    );

    $actualizarStock = $pdo->prepare(
        "UPDATE productos SET stock = stock - ? WHERE id = ?"
    );

    foreach ($lineas as $linea) {
        $insertLinea->execute([
            $pedidoId,
            $linea["producto_id"],
            $linea["nombre"],
            $linea["precio"],
            $linea["cantidad"],
            $linea["subtotal"]
        ]);

        $actualizarStock->execute([
            $linea["cantidad"],
            $linea["producto_id"]
        ]);
    }

    $pdo->commit();

    http_response_code(201);
    echo json_encode([
        "mensaje" => "Pedido creado correctamente",
        "pedido_id" => $pedidoId,
        "base_imponible" => $base,
        "iva" => $iva,
        "total" => $total
    ], JSON_UNESCAPED_UNICODE);

} catch (InvalidArgumentException $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    http_response_code(400);
    echo json_encode(["error" => $e->getMessage()], JSON_UNESCAPED_UNICODE);

} catch (Throwable $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    error_log($e->getMessage());
    http_response_code(500);
    echo json_encode(["error" => "No se pudo crear el pedido"]);
}