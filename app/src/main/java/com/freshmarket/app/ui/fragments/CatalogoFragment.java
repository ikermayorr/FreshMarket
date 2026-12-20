
package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.ui.adapters.ProductoAdapter;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class CatalogoFragment extends Fragment {

    private RecyclerView rvProductos;
    private TextInputEditText edtBuscarProducto;

    private ProductoAdapter productoAdapter;
    private CarritoDAO carritoDAO;

    private final List<Producto> listaProductos = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View vista = inflater.inflate(R.layout.fragment_catalogo, container, false);

        rvProductos = vista.findViewById(R.id.rvProductos);
        edtBuscarProducto = vista.findViewById(R.id.edtBuscarProducto);

        carritoDAO = new CarritoDAO(requireContext());

        cargarProductosPrueba();
        configurarRecyclerView();
        configurarBuscador();

        return vista;
    }

    private void cargarProductosPrueba() {

        listaProductos.clear();

        listaProductos.add(new Producto(
                1, "Manzanas", "Manzanas frescas", "Fruta",
                2.49, 30, ""
        ));

        listaProductos.add(new Producto(
                2, "Plátanos", "Plátanos naturales", "Fruta",
                1.89, 25, ""
        ));

        listaProductos.add(new Producto(
                3, "Leche entera", "Leche de vaca", "Lácteos",
                1.15, 40, ""
        ));

        listaProductos.add(new Producto(
                4, "Huevos", "Docena de huevos", "Huevos",
                2.75, 20, ""
        ));

        listaProductos.add(new Producto(
                5, "Pan integral", "Pan recién hecho", "Panadería",
                1.60, 15, ""
        ));

        listaProductos.add(new Producto(
                6, "Aguacates", "Aguacates frescos", "Fruta",
                3.20, 12, ""
        ));
    }

    private void configurarRecyclerView() {

        rvProductos.setLayoutManager(new LinearLayoutManager(requireContext()));

        productoAdapter = new ProductoAdapter(
                requireContext(),
                listaProductos,
                carritoDAO
        );

        rvProductos.setAdapter(productoAdapter);
    }

    private void configurarBuscador() {

        edtBuscarProducto.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {

                String busqueda = s.toString().toLowerCase().trim();

                List<Producto> resultados = new ArrayList<>();

                for (Producto producto : listaProductos) {

                    if (producto.getNombre().toLowerCase().contains(busqueda)
                            || producto.getCategoria().toLowerCase().contains(busqueda)) {

                        resultados.add(producto);
                    }
                }

                productoAdapter.actualizarLista(resultados);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
