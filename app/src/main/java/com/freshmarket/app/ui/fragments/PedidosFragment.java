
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

        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));

        pedidoAdapter = new PedidoAdapter(this::mostrarDetallePedido);

        rvPedidos.setAdapter(pedidoAdapter);

        cargarPedidos();

        return vista;
    }

    private void cargarPedidos() {

        progressPedidos.setVisibility(View.VISIBLE);
        txtEstadoPedidos.setVisibility(View.GONE);

        ApiService apiService = RetrofitClient.getApiService();

        apiService.obtenerPedidos().enqueue(new Callback<PedidosResponse>() {

            @Override
            public void onResponse(Call<PedidosResponse> call,
                                   Response<PedidosResponse> response) {

                if (!isAdded()) return;

                progressPedidos.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {

                    List<Pedido> pedidos = response.body().getPedidos();

                    if (pedidos == null || pedidos.isEmpty()) {
                        txtEstadoPedidos.setText("Todavía no tienes pedidos.");
                        txtEstadoPedidos.setVisibility(View.VISIBLE);
                    } else {
                        pedidoAdapter.actualizarLista(pedidos);
                    }

                } else {
                    txtEstadoPedidos.setText(
                            "No se ha podido cargar el historial. Código: "
                                    + response.code()
                    );
                    txtEstadoPedidos.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<PedidosResponse> call, Throwable t) {

                if (!isAdded()) return;

                progressPedidos.setVisibility(View.GONE);

                txtEstadoPedidos.setText(
                        "Error de conexión: " + t.getMessage()
                );

                txtEstadoPedidos.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarDetallePedido(Pedido pedido) {

        StringBuilder detalle = new StringBuilder();

        detalle.append("Pedido #").append(pedido.getId());

        detalle.append("\nCliente: ")
                .append(pedido.getClienteNombre());

        detalle.append("\nDirección: ")
                .append(pedido.getDireccion());

        detalle.append("\nFecha: ")
                .append(pedido.getFechaPedido());

        detalle.append("\nArtículos: ")
                .append(pedido.getNumeroArticulos());

        detalle.append("\n\nPRODUCTOS\n");

        List<LineaPedido> items = pedido.getItems();

        if (items != null && !items.isEmpty()) {

            for (LineaPedido item : items) {

                detalle.append("\n")
                        .append(item.getNombreProducto());

                detalle.append("\n")
                        .append(item.getCantidad())
                        .append(" x ")
                        .append(String.format(
                                Locale.getDefault(),
                                "%.2f €",
                                item.getPrecioUnitario()
                        ));

                detalle.append(" = ")
                        .append(String.format(
                                Locale.getDefault(),
                                "%.2f €",
                                item.getSubtotal()
                        ));

                detalle.append("\n");
            }

        } else {
            detalle.append("\nNo hay productos disponibles.");
        }

        detalle.append("\n--------------------------");

        detalle.append("\nBase imponible: ")
                .append(String.format(
                        Locale.getDefault(),
                        "%.2f €",
                        pedido.getBaseImponible()
                ));

        detalle.append("\nIVA (10%): ")
                .append(String.format(
                        Locale.getDefault(),
                        "%.2f €",
                        pedido.getIva()
                ));

        detalle.append("\n\nTOTAL: ")
                .append(String.format(
                        Locale.getDefault(),
                        "%.2f €",
                        pedido.getTotal()
                ));

        new AlertDialog.Builder(requireContext())
                .setTitle("Detalle del pedido")
                .setMessage(detalle.toString())
                .setPositiveButton("Cerrar", null)
                .show();
    }
}
