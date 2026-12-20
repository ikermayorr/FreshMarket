
package com.freshmarket.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.ui.fragments.CatalogoFragment;
import com.freshmarket.app.ui.fragments.CarritoFragment;
import com.freshmarket.app.ui.fragments.PedidosFragment;
import com.freshmarket.app.ui.fragments.FavoritosFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.badge.BadgeDrawable;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private CarritoDAO carritoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottom_navigation);

        carritoDAO = new CarritoDAO(this);

        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment fragment;
            int id = item.getItemId();

            if (id == R.id.nav_catalogo) {
                fragment = new CatalogoFragment();

            } else if (id == R.id.nav_carrito) {
                fragment = new CarritoFragment();

            } else if (id == R.id.nav_pedidos) {
                fragment = new PedidosFragment();

            } else if (id == R.id.nav_favoritos) {
                fragment = new FavoritosFragment();

            } else {
                return false;
            }

            cargarFragment(fragment);
            return true;
        });

        actualizarBadgeCarrito();

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_catalogo);
        }
    }

    private void cargarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public void actualizarBadgeCarrito() {

        int cantidadTotal = 0;

        for (ItemCarrito item : carritoDAO.obtenerCarrito()) {
            cantidadTotal += item.getCantidad();
        }

        BadgeDrawable badge =
                bottomNavigation.getOrCreateBadge(R.id.nav_carrito);

        badge.setNumber(cantidadTotal);
        badge.setVisible(cantidadTotal > 0);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (carritoDAO != null && bottomNavigation != null) {
            actualizarBadgeCarrito();
        }
    }
}
