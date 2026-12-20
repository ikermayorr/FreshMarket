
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

    // Consulta inicial: solo productos activos con stock
    $sql = "SELECT id, nombre, descripcion, categoria, precio,
                   stock, imagen_url
            FROM productos
            WHERE activo = 1 AND stock > 0";

    $parametros = [];

    // Filtro por categoría
    if (!empty($_GET["categoria"])) {
        $sql .= " AND categoria = ?";
        $parametros[] = trim($_GET["categoria"]);
    }

    // Búsqueda por nombre
    if (!empty($_GET["q"])) {
        $sql .= " AND nombre LIKE ?";
        $parametros[] = "%" . trim($_GET["q"]) . "%";
    }

    $sql .= " ORDER BY nombre ASC";

    $stmt = $pdo->prepare($sql);
    $stmt->execute($parametros);

    $productos = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // Convertir los valores numéricos
    foreach ($productos as &$producto) {
        $producto["id"] = (int)$producto["id"];
        $producto["precio"] = (float)$producto["precio"];
        $producto["stock"] = (int)$producto["stock"];
    }
    unset($producto);

    echo json_encode([
        "estado" => "ok",
        "productos" => $productos
    ], JSON_UNESCAPED_UNICODE);

} catch (PDOException $e) {

    error_log($e->getMessage());

    http_response_code(500);

    echo json_encode([
        "estado" => "error",
        "error" => "No se pudieron obtener los productos"
    ], JSON_UNESCAPED_UNICODE);
}
