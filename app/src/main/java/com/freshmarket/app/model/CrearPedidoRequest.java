
package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CrearPedidoRequest {

    @SerializedName("cliente_nombre")
    private String clienteNombre;

    private String direccion;
    private String notas;
    private List<ItemPedidoRequest> items;

    public CrearPedidoRequest(String clienteNombre, String direccion,
                              String notas, List<ItemPedidoRequest> items) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.notas = notas;
        this.items = items;
    }
}
