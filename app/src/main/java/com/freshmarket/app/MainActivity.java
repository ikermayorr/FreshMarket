
package com.freshmarket.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.ui.fragments.CatalogoFragment;
import com.freshmarket.app.ui.fragments.CarritoFragment;
import com.freshmarket.app.ui.fragments.PedidosFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottom_navigation);

        // Configurar la navegación inferior
        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment fragment;

            int id = item.getItemId();

            if (id == R.id.nav_catalogo) {
                fragment = new CatalogoFragment();

            } else if (id == R.id.nav_carrito) {
                fragment = new CarritoFragment();

            } else if (id == R.id.nav_pedidos) {
                fragment = new PedidosFragment();

            } else {
                return false;
            }

            cargarFragment(fragment);
            return true;
        });

        // Mostrar catálogo al iniciar la aplicación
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
}
