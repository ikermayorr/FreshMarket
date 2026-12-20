
package com.freshmarket.app.network;

import com.freshmarket.app.model.ProductosResponse;
import com.freshmarket.app.model.CrearPedidoRequest;
import com.freshmarket.app.model.CrearPedidoResponse;
import com.freshmarket.app.model.PedidosResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @GET("productos.php")
    Call<ProductosResponse> obtenerProductos();

    @POST("crear_pedido.php")
    Call<CrearPedidoResponse> crearPedido(
            @Body CrearPedidoRequest pedido
    );

    @GET("historial_pedidos.php")
    Call<PedidosResponse> obtenerPedidos();
}
