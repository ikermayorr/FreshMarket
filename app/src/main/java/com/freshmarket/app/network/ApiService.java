
package com.freshmarket.app.network;

import com.freshmarket.app.model.ProductosResponse;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    @GET("productos.php")
    Call<ProductosResponse> obtenerProductos();
}
