
package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CarritoFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        TextView texto = new TextView(requireContext());

        texto.setText("CARRITO\n\nAquí aparecerán tus productos");
        texto.setTextSize(22);
        texto.setGravity(Gravity.CENTER);

        return texto;
    }
}
