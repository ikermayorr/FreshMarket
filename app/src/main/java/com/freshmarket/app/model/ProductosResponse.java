
package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ProductosResponse {

    @SerializedName("productos")
    private List<Producto> productos;

    public List<Producto> getProductos() {
        return productos;
    }
}
