
package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.model.LineaPedido;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.model.PedidosResponse;
import com.freshmarket.app.network.ApiService;
import com.freshmarket.app.network.RetrofitClient;
import com.freshmarket.app.ui.adapters.PedidoAdapter;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosFragment extends Fragment {

    private PedidoAdapter pedidoAdapter;
    private ProgressBar progressPedidos;
    private TextView txtEstadoPedidos;
    private RecyclerView rvPedidos;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View vista = inflater.inflate(
                R.layout.fragment_pedidos,
                container,
                false
        );

        rvPedidos = vista.findViewById(R.id.rvPedidos);
        progressPedidos = vista.findViewById(R.id.progressPedidos);
        txtEstadoPedidos = vista.findViewById(R.id.txtEstadoPedidos);

        rvPedidos.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        pedidoAdapter = new PedidoAdapter(
                this::mostrarDetallePedido
        );

        rvPedidos.setAdapter(pedidoAdapter);

        cargarPedidos();

        return vista;
    }

    private void cargarPedidos() {

        progressPedidos.setVisibility(View.VISIBLE);
        txtEstadoPedidos.setVisibility(View.GONE);

        ApiService apiService = RetrofitClient.getApiService();

        apiService.obtenerPedidos().enqueue(
                new Callback<PedidosResponse>() {

                    @Override
                    public void onResponse(
                            Call<PedidosResponse> call,
                            Response<PedidosResponse> response) {

                        if (!isAdded()) return;

                        progressPedidos.setVisibility(View.GONE);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            List<Pedido> pedidos =
                                    response.body().getPedidos();

                            if (pedidos == null || pedidos.isEmpty()) {

                                txtEstadoPedidos.setText(
                                        getString(R.string.sin_pedidos)
                                );

                                txtEstadoPedidos.setVisibility(View.VISIBLE);

                            } else {

                                pedidoAdapter.actualizarLista(pedidos);
                            }

                        } else {

                            txtEstadoPedidos.setText(
                                    getString(
                                            R.string.error_historial,
                                            response.code()
                                    )
                            );

                            txtEstadoPedidos.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PedidosResponse> call,
                            Throwable t) {

                        if (!isAdded()) return;

                        progressPedidos.setVisibility(View.GONE);

                        txtEstadoPedidos.setText(
                                getString(
                                        R.string.error_conexion_historial,
                                        t.getMessage()
                                )
                        );

                        txtEstadoPedidos.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void mostrarDetallePedido(Pedido pedido) {

        StringBuilder detalle = new StringBuilder();

        detalle.append(
                getString(R.string.pedido_numero, pedido.getId())
        );

        detalle.append("\n")
                .append(
                        getString(
                                R.string.cliente,
                                pedido.getClienteNombre()
                        )
                );

        detalle.append("\n")
                .append(
                        getString(
                                R.string.direccion_detalle,
                                pedido.getDireccion()
                        )
                );

        detalle.append("\n")
                .append(
                        getString(
                                R.string.fecha_detalle,
                                pedido.getFechaPedido()
                        )
                );

        detalle.append("\n")
                .append(
                        getString(
                                R.string.articulos_detalle,
                                pedido.getNumeroArticulos()
                        )
                );

        detalle.append("\n\n")
                .append(getString(R.string.productos_detalle))
                .append("\n");

        List<LineaPedido> items = pedido.getItems();

        if (items != null && !items.isEmpty()) {

            for (LineaPedido item : items) {

                detalle.append("\n")
                        .append(item.getNombreProducto());

                detalle.append("\n")
                        .append(
                                getString(
                                        R.string.cantidad_precio_detalle,
                                        item.getCantidad(),
                                        String.format(
                                                Locale.getDefault(),
                                                "%.2f",
                                                item.getPrecioUnitario()
                                        )
                                )
                        );

                detalle.append(
                        getString(
                                R.string.subtotal_linea_detalle,
                                item.getSubtotal()
                        )
                );

                detalle.append("\n");
            }

        } else {

            detalle.append("\n")
                    .append(getString(R.string.sin_productos_detalle));
        }

        detalle.append("\n--------------------------");

        detalle.append("\n")
                .append(
                        getString(
                                R.string.base_imponible,
                                pedido.getBaseImponible()
                        )
                );

        detalle.append("\n")
                .append(
                        getString(
                                R.string.iva,
                                pedido.getIva()
                        )
                );

        detalle.append("\n\n")
                .append(
                        getString(
                                R.string.total,
                                pedido.getTotal()
                        )
                );

        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.detalle_pedido))
                .setMessage(detalle.toString())
                .setPositiveButton(
                        getString(R.string.cerrar),
                        null
                )
                .show();
    }
}
