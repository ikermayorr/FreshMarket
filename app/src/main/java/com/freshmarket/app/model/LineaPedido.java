
package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

public class LineaPedido {

    @SerializedName("producto_id")
    private int productoId;

    @SerializedName("nombre_producto")
    private String nombreProducto;

    @SerializedName("precio_unitario")
    private double precioUnitario;

    private int cantidad;
    private double subtotal;

    public int getProductoId() {
        return productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getSubtotal() {
        return subtotal;
    }
}
