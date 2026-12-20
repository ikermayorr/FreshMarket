
package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

public class ItemPedidoRequest {

    @SerializedName("producto_id")
    private int productoId;

    private int cantidad;

    public ItemPedidoRequest(int productoId, int cantidad) {
        this.productoId = productoId;
        this.cantidad = cantidad;
    }
}
