
package com.freshmarket.app.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private final Context context;
    private final List<Producto> listaProductos;
    private final CarritoDAO carritoDAO;

    private final Map<Integer, Integer> cantidades = new HashMap<>();

    public ProductoAdapter(Context context, List<Producto> listaProductos, CarritoDAO carritoDAO) {
        this.context = context;
        this.listaProductos = new ArrayList<>(listaProductos);
        this.carritoDAO = carritoDAO;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(context)
                .inflate(R.layout.item_producto, parent, false);

        return new ProductoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {

        Producto producto = listaProductos.get(position);
        int productoId = producto.getId();

        holder.txtNombre.setText(producto.getNombre());
        holder.txtCategoria.setText(producto.getCategoria());

        holder.txtPrecio.setText(
                context.getString(
                        R.string.precio_producto,
                        producto.getPrecio()
                )
        );

        holder.txtStock.setText(
                context.getString(
                        R.string.stock_producto,
                        producto.getStock()
                )
        );

        Glide.with(context)
                .load(producto.getImagenUrl())
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(holder.imgProducto);

        int cantidadSeleccionada = cantidades.containsKey(productoId)
                ? cantidades.get(productoId)
                : 1;

        holder.txtCantidad.setText(String.valueOf(cantidadSeleccionada));

        // FAVORITOS
        actualizarIconoFavorito(holder, productoId);

        holder.btnFavorito.setOnClickListener(v -> {

            if (carritoDAO.esFavorito(productoId)) {

                carritoDAO.eliminarFavorito(productoId);

                Toast.makeText(
                        context,
                        context.getString(R.string.favorito_eliminado),
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                carritoDAO.agregarFavorito(producto);

                Toast.makeText(
                        context,
                        context.getString(R.string.favorito_anadido),
                        Toast.LENGTH_SHORT
                ).show();
            }

            actualizarIconoFavorito(holder, productoId);
        });

        // DISMINUIR CANTIDAD
        holder.btnDisminuir.setOnClickListener(v -> {

            int cantidad = cantidades.containsKey(productoId)
                    ? cantidades.get(productoId)
                    : 1;

            if (cantidad > 1) {

                cantidad--;

                cantidades.put(productoId, cantidad);

                holder.txtCantidad.setText(String.valueOf(cantidad));
            }
        });

        // AUMENTAR CANTIDAD
        holder.btnAumentar.setOnClickListener(v -> {

            int cantidad = cantidades.containsKey(productoId)
                    ? cantidades.get(productoId)
                    : 1;

            if (cantidad < producto.getStock()) {

                cantidad++;

                cantidades.put(productoId, cantidad);

                holder.txtCantidad.setText(String.valueOf(cantidad));

            } else {

                Toast.makeText(
                        context,
                        context.getString(R.string.sin_stock),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // AÑADIR AL CARRITO
        holder.btnAgregarCarrito.setOnClickListener(v -> {

            int cantidad = cantidades.containsKey(productoId)
                    ? cantidades.get(productoId)
                    : 1;

            boolean resultado = carritoDAO.agregarProducto(
                    producto,
                    cantidad
            );

            if (resultado) {

                Toast.makeText(
                        context,
                        context.getString(R.string.producto_anadido),
                        Toast.LENGTH_SHORT
                ).show();

                // Actualizar contador del carrito
                if (context instanceof MainActivity) {

                    ((MainActivity) context).actualizarBadgeCarrito();
                }

                cantidades.put(productoId, 1);

                holder.txtCantidad.setText(
                        context.getString(R.string.cantidad_uno)
                );

            } else {

                Toast.makeText(
                        context,
                        context.getString(R.string.producto_no_anadido),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void actualizarIconoFavorito(
            ProductoViewHolder holder,
            int productoId) {

        if (carritoDAO.esFavorito(productoId)) {

            holder.btnFavorito.setText("❤️");

        } else {

            holder.btnFavorito.setText("🤍");
        }
    }

    public void actualizarLista(List<Producto> nuevosProductos) {

        listaProductos.clear();
        listaProductos.addAll(nuevosProductos);

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProducto;

        TextView txtNombre;
        TextView txtCategoria;
        TextView txtPrecio;
        TextView txtStock;
        TextView txtCantidad;
        TextView btnFavorito;

        Button btnDisminuir;
        Button btnAumentar;
        Button btnAgregarCarrito;

        public ProductoViewHolder(@NonNull View itemView) {

            super(itemView);

            imgProducto = itemView.findViewById(R.id.imgProducto);

            txtNombre = itemView.findViewById(R.id.txtNombreProducto);
            txtCategoria = itemView.findViewById(R.id.txtCategoriaProducto);
            txtPrecio = itemView.findViewById(R.id.txtPrecioProducto);
            txtStock = itemView.findViewById(R.id.txtStockProducto);

            txtCantidad = itemView.findViewById(R.id.txtCantidad);
            btnFavorito = itemView.findViewById(R.id.btnFavorito);

            btnDisminuir = itemView.findViewById(R.id.btnDisminuir);
            btnAumentar = itemView.findViewById(R.id.btnAumentar);
            btnAgregarCarrito = itemView.findViewById(R.id.btnAgregarCarrito);
        }
    }
}
