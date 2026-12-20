
package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

public class CrearPedidoResponse {

    @SerializedName("pedido_id")
    private int pedidoId;

    @SerializedName("base_imponible")
    private double baseImponible;

    private double iva;
    private double total;

    public int getPedidoId() {
        return pedidoId;
    }

    public double getBaseImponible() {
        return baseImponible;
    }

    public double getIva() {
        return iva;
    }

    public double getTotal() {
        return total;
    }
}
