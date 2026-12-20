
package com.freshmarket.app.ui.fragments;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.model.ProductosResponse;
import com.freshmarket.app.network.RetrofitClient;
import com.freshmarket.app.ui.adapters.ProductoAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoFragment extends Fragment {

    private static final String TAG = "FRESHMARKET";

    private static final String PERMISO_RED_LOCAL =
            "android.permission.ACCESS_LOCAL_NETWORK";

    private RecyclerView rvProductos;
    private ProgressBar progressCatalogo;
    private TextInputEditText edtBuscarProducto;
    private ChipGroup chipGroupCategorias;

    private ProductoAdapter productoAdapter;
    private CarritoDAO carritoDAO;

    private String categoriaSeleccionada = "Todas";

    private final List<Producto> listaProductos = new ArrayList<>();

    private Call<ProductosResponse> llamadaProductos;

    private final ActivityResultLauncher<String> solicitarPermisoRedLocal =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    concedido -> {

                        if (concedido) {
                            Log.d(TAG, "Permiso de red local concedido");
                            iniciarCargaCatalogo();

                        } else {
                            Log.e(TAG, "Permiso de red local denegado");

                            if (isAdded()) {
                                Toast.makeText(
                                        requireContext(),
                                        "Necesitas permitir el acceso a la red local para cargar los productos.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                    }
            );

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View vista = inflater.inflate(
                R.layout.fragment_catalogo,
                container,
                false
        );

        rvProductos = vista.findViewById(R.id.rvProductos);
        progressCatalogo = vista.findViewById(R.id.progressCatalogo);
        edtBuscarProducto = vista.findViewById(R.id.edtBuscarProducto);
        chipGroupCategorias = vista.findViewById(R.id.chipGroupCategorias);

        carritoDAO = new CarritoDAO(requireContext());

        rvProductos.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        productoAdapter = new ProductoAdapter(
                requireContext(),
                listaProductos,
                carritoDAO
        );

        rvProductos.setAdapter(productoAdapter);

        configurarBuscador();
        configurarFiltros(vista);

        comprobarPermisoRedLocal();

        return vista;
    }

    private void comprobarPermisoRedLocal() {

        if (Build.VERSION.SDK_INT >= 37) {

            int resultado = ContextCompat.checkSelfPermission(
                    requireContext(),
                    PERMISO_RED_LOCAL
            );

            if (resultado == PackageManager.PERMISSION_GRANTED) {

                Log.d(TAG, "Permiso de red local ya concedido");
                iniciarCargaCatalogo();

            } else {

                Log.d(TAG, "Solicitando permiso de red local");

                solicitarPermisoRedLocal.launch(PERMISO_RED_LOCAL);
            }

        } else {

            iniciarCargaCatalogo();
        }
    }

    private void iniciarCargaCatalogo() {

        if (!isAdded()) {
            return;
        }

        Log.d(TAG, "Iniciando conexión con FreshMarket API");

        cargarProductosDesdeAPI();
    }

    private void cargarProductosDesdeAPI() {

        if (!isAdded()) {
            return;
        }

        Log.d(TAG, "Iniciando petición Retrofit");

        progressCatalogo.setVisibility(View.VISIBLE);

        llamadaProductos = RetrofitClient
                .getApiService()
                .obtenerProductos();

        llamadaProductos.enqueue(new Callback<ProductosResponse>() {

            @Override
            public void onResponse(
                    @NonNull Call<ProductosResponse> call,
                    @NonNull Response<ProductosResponse> response) {

                Log.d(TAG, "Código HTTP: " + response.code());

                if (!isAdded()) {
                    return;
                }

                progressCatalogo.setVisibility(View.GONE);

                if (!response.isSuccessful()) {

                    Log.e(TAG, "Error HTTP: " + response.code());

                    Toast.makeText(
                            requireContext(),
                            "No se han podido cargar los productos. Error del servidor: "
                                    + response.code(),
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                if (response.body() == null) {

                    Log.e(TAG, "Respuesta vacía del servidor");

                    Toast.makeText(
                            requireContext(),
                            "El servidor ha enviado una respuesta vacía.",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                List<Producto> recibidos =
                        response.body().getProductos();

                if (recibidos == null) {

                    Log.e(TAG, "La lista de productos es NULL");

                    Toast.makeText(
                            requireContext(),
                            "No se ha podido obtener la lista de productos.",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                Log.d(TAG, "Productos recibidos: " + recibidos.size());

                listaProductos.clear();
                listaProductos.addAll(recibidos);

                aplicarFiltros();

                Log.d(TAG, "Adaptador actualizado correctamente");

                Toast.makeText(
                        requireContext(),
                        "Catálogo actualizado: " + recibidos.size() + " productos.",
                        Toast.LENGTH_SHORT
                ).show();
            }

            @Override
            public void onFailure(
                    @NonNull Call<ProductosResponse> call,
                    @NonNull Throwable t) {

                Log.e(TAG, "Error en la petición Retrofit", t);

                if (!isAdded() || call.isCanceled()) {
                    return;
                }

                progressCatalogo.setVisibility(View.GONE);

                Toast.makeText(
                        requireContext(),
                        "No se ha podido conectar con FreshMarket. Comprueba que XAMPP esté iniciado y vuelve a intentarlo.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void configurarBuscador() {

        edtBuscarProducto.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                aplicarFiltros();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void configurarFiltros(View vista) {

        Chip chipTodas = vista.findViewById(R.id.chipTodas);

        chipTodas.setChecked(true);

        chipGroupCategorias.setOnCheckedStateChangeListener(
                (group, checkedIds) -> {

                    if (checkedIds.isEmpty()) {
                        categoriaSeleccionada = "Todas";

                    } else {

                        int id = checkedIds.get(0);

                        if (id == R.id.chipFruta) {
                            categoriaSeleccionada = "Fruta";

                        } else if (id == R.id.chipVerduras) {
                            categoriaSeleccionada = "Verduras";

                        } else if (id == R.id.chipLacteos) {
                            categoriaSeleccionada = "Lácteos";

                        } else if (id == R.id.chipHuevos) {
                            categoriaSeleccionada = "Huevos";

                        } else if (id == R.id.chipPanaderia) {
                            categoriaSeleccionada = "Panadería";

                        } else if (id == R.id.chipBebidas) {
                            categoriaSeleccionada = "Bebidas";

                        } else if (id == R.id.chipDespensa) {
                            categoriaSeleccionada = "Despensa";

                        } else {
                            categoriaSeleccionada = "Todas";
                        }
                    }

                    aplicarFiltros();
                }
        );
    }

    private void aplicarFiltros() {

        String busqueda = "";

        if (edtBuscarProducto.getText() != null) {
            busqueda = edtBuscarProducto.getText()
                    .toString()
                    .toLowerCase(Locale.ROOT)
                    .trim();
        }

        List<Producto> resultados = new ArrayList<>();

        for (Producto producto : listaProductos) {

            String nombre = producto.getNombre() == null
                    ? ""
                    : producto.getNombre().toLowerCase(Locale.ROOT);

            String categoria = producto.getCategoria() == null
                    ? ""
                    : producto.getCategoria();

            boolean coincideBusqueda =
                    nombre.contains(busqueda)
                            || categoria.toLowerCase(Locale.ROOT).contains(busqueda);

            boolean coincideCategoria =
                    categoriaSeleccionada.equals("Todas")
                            || categoria.equalsIgnoreCase(categoriaSeleccionada);

            if (coincideBusqueda && coincideCategoria) {
                resultados.add(producto);
            }
        }

        productoAdapter.actualizarLista(resultados);

        Log.d(TAG, "Productos visibles: " + resultados.size());
    }

    @Override
    public void onDestroyView() {

        if (llamadaProductos != null) {
            llamadaProductos.cancel();
        }

        super.onDestroyView();
    }
}
