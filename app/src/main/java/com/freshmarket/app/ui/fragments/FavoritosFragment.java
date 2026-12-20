
package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.ui.adapters.FavoritoAdapter;

import java.util.ArrayList;

public class FavoritosFragment extends Fragment {

    private RecyclerView rvFavoritos;
    private TextView txtEstadoFavoritos;
    private CarritoDAO carritoDAO;
    private FavoritoAdapter favoritoAdapter;
    private ArrayList<Producto> listaFavoritos;

    public FavoritosFragment() {
        // Constructor vacío obligatorio
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_favoritos,
                container,
                false
        );

        rvFavoritos = view.findViewById(R.id.rvFavoritos);
        txtEstadoFavoritos = view.findViewById(R.id.txtEstadoFavoritos);

        rvFavoritos.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        carritoDAO = new CarritoDAO(requireContext());

        cargarFavoritos();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (carritoDAO != null && rvFavoritos != null) {
            cargarFavoritos();
        }
    }

    private void cargarFavoritos() {

        listaFavoritos = carritoDAO.obtenerFavoritos();

        if (listaFavoritos.isEmpty()) {

            rvFavoritos.setVisibility(View.GONE);
            txtEstadoFavoritos.setVisibility(View.VISIBLE);
            txtEstadoFavoritos.setText(R.string.sin_favoritos);

        } else {

            rvFavoritos.setVisibility(View.VISIBLE);
            txtEstadoFavoritos.setVisibility(View.GONE);

            favoritoAdapter = new FavoritoAdapter(
                    requireContext(),
                    listaFavoritos,
                    carritoDAO
            );

            rvFavoritos.setAdapter(favoritoAdapter);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        rvFavoritos = null;
        txtEstadoFavoritos = null;
    }
}
