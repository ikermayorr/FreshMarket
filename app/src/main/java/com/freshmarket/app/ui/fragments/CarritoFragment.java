
package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.ui.adapters.CarritoAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class CarritoFragment extends Fragment {

    private CarritoDAO carritoDAO;
    private CarritoAdapter carritoAdapter;

    private TextView txtBaseImponible;
    private TextView txtIva;
    private TextView txtTotal;
    private MaterialButton btnConfirmarPedido;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View vista = inflater.inflate(R.layout.fragment_carrito, container, false);

        carritoDAO = new CarritoDAO(requireContext());

        RecyclerView rvCarrito = vista.findViewById(R.id.rvCarrito);
        txtBaseImponible = vista.findViewById(R.id.txtBaseImponible);
        txtIva = vista.findViewById(R.id.txtIva);
        txtTotal = vista.findViewById(R.id.txtTotal);
        btnConfirmarPedido = vista.findViewById(R.id.btnConfirmarPedido);

        rvCarrito.setLayoutManager(new LinearLayoutManager(requireContext()));

        carritoAdapter = new CarritoAdapter(
                requireContext(),
                carritoDAO,
                this::actualizarCarrito
        );

        rvCarrito.setAdapter(carritoAdapter);

        btnConfirmarPedido.setOnClickListener(v ->
                Toast.makeText(requireContext(),
                        "La confirmación de pedidos la implementaremos después",
                        Toast.LENGTH_SHORT).show()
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

        List<ItemCarrito> productos = carritoDAO.obtenerCarrito();
        carritoAdapter.actualizarLista(productos);

        double baseImponible = carritoDAO.calcularSubtotal();
        double iva = baseImponible * 0.10;
        double total = baseImponible + iva;

        txtBaseImponible.setText(String.format(Locale.getDefault(),
                "Base imponible: %.2f €", baseImponible));

        txtIva.setText(String.format(Locale.getDefault(),
                "IVA (10%%): %.2f €", iva));

        txtTotal.setText(String.format(Locale.getDefault(),
                "Total: %.2f €", total));

        btnConfirmarPedido.setEnabled(!productos.isEmpty());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
