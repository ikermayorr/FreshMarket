
package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.MainActivity;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.ItemPedidoRequest;
import com.freshmarket.app.model.CrearPedidoRequest;
import com.freshmarket.app.model.CrearPedidoResponse;
import com.freshmarket.app.network.ApiService;
import com.freshmarket.app.network.RetrofitClient;
import com.freshmarket.app.ui.adapters.CarritoAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CarritoFragment extends Fragment {

    private CarritoDAO carritoDAO;
    private CarritoAdapter carritoAdapter;

    private TextView txtBaseImponible;
    private TextView txtIva;
    private TextView txtTotal;
    private MaterialButton btnConfirmarPedido;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View vista = inflater.inflate(
                R.layout.fragment_carrito,
                container,
                false
        );

        carritoDAO = new CarritoDAO(requireContext());

        RecyclerView rvCarrito = vista.findViewById(R.id.rvCarrito);
        txtBaseImponible = vista.findViewById(R.id.txtBaseImponible);
        txtIva = vista.findViewById(R.id.txtIva);
        txtTotal = vista.findViewById(R.id.txtTotal);
        btnConfirmarPedido = vista.findViewById(R.id.btnConfirmarPedido);
        progressBar = vista.findViewById(R.id.progressBarPedido);

        rvCarrito.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        carritoAdapter = new CarritoAdapter(
                requireContext(),
                carritoDAO,
                this::actualizarCarrito
        );

        rvCarrito.setAdapter(carritoAdapter);

        progressBar.setVisibility(View.GONE);

        btnConfirmarPedido.setOnClickListener(
                v -> mostrarFormularioPedido()
        );

        actualizarCarrito();

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (carritoDAO != null) {
            actualizarCarrito();
        }
    }

    private void actualizarCarrito() {

        if (carritoDAO == null || carritoAdapter == null) {
            return;
        }

        List<ItemCarrito> productos = carritoDAO.obtenerCarrito();

        carritoAdapter.actualizarLista(productos);

        double baseImponible = carritoDAO.calcularSubtotal();
        double iva = baseImponible * 0.10;
        double total = baseImponible + iva;

        txtBaseImponible.setText(
                getString(R.string.base_imponible, baseImponible)
        );

        txtIva.setText(
                getString(R.string.iva, iva)
        );

        txtTotal.setText(
                getString(R.string.total, total)
        );

        btnConfirmarPedido.setEnabled(!productos.isEmpty());

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
    }

    private void mostrarFormularioPedido() {

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);

        int margen = (int) (
                20 * getResources().getDisplayMetrics().density
        );

        layout.setPadding(margen, margen, margen, 0);

        EditText edtNombre = new EditText(requireContext());
        edtNombre.setHint(getString(R.string.nombre_cliente));
        edtNombre.setSingleLine(true);

        EditText edtDireccion = new EditText(requireContext());
        edtDireccion.setHint(getString(R.string.direccion_entrega));
        edtDireccion.setSingleLine(true);

        EditText edtNotas = new EditText(requireContext());
        edtNotas.setHint(getString(R.string.notas_adicionales));
        edtNotas.setMinLines(2);

        layout.addView(edtNombre);
        layout.addView(edtDireccion);
        layout.addView(edtNotas);

        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.titulo_confirmar_pedido))
                .setMessage(getString(R.string.mensaje_confirmar_pedido))
                .setView(layout)
                .setNegativeButton(
                        getString(R.string.cancelar),
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        getString(R.string.enviar_pedido),
                        (dialog, which) -> {

                            String nombre = edtNombre.getText()
                                    .toString().trim();

                            String direccion = edtDireccion.getText()
                                    .toString().trim();

                            String notas = edtNotas.getText()
                                    .toString().trim();

                            if (nombre.isEmpty() || direccion.isEmpty()) {

                                Toast.makeText(
                                        requireContext(),
                                        getString(R.string.datos_obligatorios),
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            enviarPedido(nombre, direccion, notas);
                        }
                )
                .show();
    }

    private void enviarPedido(String nombre,
                              String direccion,
                              String notas) {

        List<ItemCarrito> productos = carritoDAO.obtenerCarrito();

        if (productos.isEmpty()) {

            Toast.makeText(
                    requireContext(),
                    getString(R.string.carrito_vacio_confirmacion),
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        List<ItemPedidoRequest> itemsPedido = new ArrayList<>();

        for (ItemCarrito item : productos) {

            itemsPedido.add(
                    new ItemPedidoRequest(
                            item.getProductoId(),
                            item.getCantidad()
                    )
            );
        }

        CrearPedidoRequest pedido = new CrearPedidoRequest(
                nombre,
                direccion,
                notas,
                itemsPedido
        );

        btnConfirmarPedido.setEnabled(false);
        btnConfirmarPedido.setText(
                getString(R.string.enviando_pedido)
        );

        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = RetrofitClient.getApiService();

        Call<CrearPedidoResponse> llamada =
                apiService.crearPedido(pedido);

        llamada.enqueue(new Callback<CrearPedidoResponse>() {

            @Override
            public void onResponse(
                    Call<CrearPedidoResponse> call,
                    Response<CrearPedidoResponse> response) {

                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful()
                        && response.body() != null) {

                    int pedidoId = response.body().getPedidoId();

                    carritoDAO.vaciarCarrito();

                    actualizarCarrito();

                    btnConfirmarPedido.setText(
                            getString(R.string.confirmar_pedido)
                    );

                    new AlertDialog.Builder(requireContext())
                            .setTitle(
                                    getString(R.string.pedido_realizado)
                            )
                            .setMessage(
                                    getString(R.string.pedido_registrado)
                                            + "\n\n"
                                            + getString(
                                            R.string.numero_pedido,
                                            pedidoId
                                    )
                            )
                            .setPositiveButton(
                                    getString(R.string.aceptar),
                                    null
                            )
                            .show();

                } else {

                    btnConfirmarPedido.setEnabled(true);

                    btnConfirmarPedido.setText(
                            getString(R.string.confirmar_pedido)
                    );

                    Toast.makeText(
                            requireContext(),
                            getString(
                                    R.string.pedido_error_codigo,
                                    response.code()
                            ),
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<CrearPedidoResponse> call,
                    Throwable t) {

                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);

                btnConfirmarPedido.setEnabled(true);

                btnConfirmarPedido.setText(
                        getString(R.string.confirmar_pedido)
                );

                Toast.makeText(
                        requireContext(),
                        getString(
                                R.string.pedido_error_conexion,
                                t.getMessage()
                        ),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
