
package com.freshmarket.app.network;

import com.freshmarket.app.model.ProductosResponse;
import com.freshmarket.app.model.CrearPedidoRequest;
import com.freshmarket.app.model.CrearPedidoResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    // Obtener todos los productos
    @GET("productos.php")
    Call<ProductosResponse> obtenerProductos();

    // Crear un nuevo pedido
    @POST("crear_pedido.php")
    Call<CrearPedidoResponse> crearPedido(
            @Body CrearPedidoRequest pedido
    );
}
