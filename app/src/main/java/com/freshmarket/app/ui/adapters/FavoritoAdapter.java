
package com.freshmarket.app.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.MainActivity;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.Producto;

import java.util.ArrayList;

public class FavoritoAdapter extends RecyclerView.Adapter<FavoritoAdapter.FavoritoViewHolder> {

    private final Context context;
    private final ArrayList<Producto> favoritos;
    private final CarritoDAO carritoDAO;

    public FavoritoAdapter(Context context, ArrayList<Producto> favoritos,
                           CarritoDAO carritoDAO) {
        this.context = context;
        this.favoritos = favoritos;
        this.carritoDAO = carritoDAO;
    }

    @NonNull
    @Override
    public FavoritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_favorito, parent, false);

        return new FavoritoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoritoViewHolder holder, int position) {

        Producto producto = favoritos.get(position);

        holder.txtNombre.setText(producto.getNombre());
        holder.txtCategoria.setText(producto.getCategoria());

        holder.txtPrecio.setText(context.getString(
                R.string.precio_producto,
                producto.getPrecio()
        ));

        Glide.with(context)
                .load(producto.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.imgProducto);

        // AÑADIR AL CARRITO
        holder.btnAnadir.setOnClickListener(v -> {

            boolean anadido = carritoDAO.agregarProducto(producto, 1);

            if (anadido) {

                Toast.makeText(context,
                        R.string.producto_anadido,
                        Toast.LENGTH_SHORT).show();

                // Actualizar contador del carrito
                if (context instanceof MainActivity) {
                    ((MainActivity) context).actualizarBadgeCarrito();
                }

            } else {
                Toast.makeText(context,
                        R.string.producto_no_anadido,
                        Toast.LENGTH_SHORT).show();
            }
        });

        // ELIMINAR DE FAVORITOS
        holder.btnEliminar.setOnClickListener(v -> {

            boolean eliminado = carritoDAO.eliminarFavorito(producto.getId());

            if (eliminado) {

                int posicionActual = holder.getAdapterPosition();

                if (posicionActual != RecyclerView.NO_POSITION) {
                    favoritos.remove(posicionActual);
                    notifyItemRemoved(posicionActual);
                }

                Toast.makeText(context,
                        R.string.favorito_eliminado,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return favoritos.size();
    }

    static class FavoritoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProducto;
        TextView txtNombre;
        TextView txtCategoria;
        TextView txtPrecio;
        Button btnAnadir;
        ImageButton btnEliminar;

        public FavoritoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgProducto = itemView.findViewById(R.id.imgFavorito);
            txtNombre = itemView.findViewById(R.id.txtNombreFavorito);
            txtCategoria = itemView.findViewById(R.id.txtCategoriaFavorito);
            txtPrecio = itemView.findViewById(R.id.txtPrecioFavorito);
            btnAnadir = itemView.findViewById(R.id.btnAnadirFavorito);
            btnEliminar = itemView.findViewById(R.id.btnEliminarFavorito);
        }
    }
}
