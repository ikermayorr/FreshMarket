
package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PedidosResponse {

    @SerializedName("pedidos")
    private List<Pedido> pedidos;

    public List<Pedido> getPedidos() {
        return pedidos;
    }
}
