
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
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private final Context context;
    private final List<Producto> productos;
    private final CarritoDAO carritoDAO;
    private final Map<Integer, Integer> cantidades = new HashMap<>();

    public ProductoAdapter(Context context, List<Producto> productos, CarritoDAO carritoDAO) {
        this.context = context;
        this.productos = new ArrayList<>(productos);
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
        Producto producto = productos.get(position);

        holder.txtNombre.setText(producto.getNombre());
        holder.txtCategoria.setText(producto.getCategoria());
        holder.txtPrecio.setText(String.format(java.util.Locale.getDefault(),
                "%.2f €", producto.getPrecio()));
        holder.txtStock.setText("Stock: " + producto.getStock());

        int cantidad = cantidades.getOrDefault(producto.getId(), 1);
        holder.txtCantidad.setText(String.valueOf(cantidad));

        Glide.with(context)
                .load(producto.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.imgProducto);

        holder.btnAumentar.setOnClickListener(v -> {
            int actual = cantidades.getOrDefault(producto.getId(), 1);

            if (actual < producto.getStock()) {
                actual++;
                cantidades.put(producto.getId(), actual);
                holder.txtCantidad.setText(String.valueOf(actual));
            } else {
                Toast.makeText(context, "No hay más stock disponible",
                        Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnDisminuir.setOnClickListener(v -> {
            int actual = cantidades.getOrDefault(producto.getId(), 1);

            if (actual > 1) {
                actual--;
                cantidades.put(producto.getId(), actual);
                holder.txtCantidad.setText(String.valueOf(actual));
            }
        });

        holder.btnAgregarCarrito.setOnClickListener(v -> {
            int cantidadSeleccionada = cantidades.getOrDefault(producto.getId(), 1);

            boolean agregado = carritoDAO.agregarProducto(producto, cantidadSeleccionada);

            if (agregado) {
                Toast.makeText(context, "Producto añadido al carrito",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "No se pudo añadir el producto",
                        Toast.LENGTH_SHORT).show();
            }

            cantidades.put(producto.getId(), 1);
            holder.txtCantidad.setText("1");
        });
    }

    public void actualizarLista(List<Producto> nuevaLista) {
        productos.clear();
        productos.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProducto;
        TextView txtNombre;
        TextView txtCategoria;
        TextView txtPrecio;
        TextView txtStock;
        TextView txtCantidad;
        Button btnDisminuir;
        Button btnAumentar;
        com.google.android.material.button.MaterialButton btnAgregarCarrito;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgProducto = itemView.findViewById(R.id.imgProducto);
            txtNombre = itemView.findViewById(R.id.txtNombreProducto);
            txtCategoria = itemView.findViewById(R.id.txtCategoriaProducto);
            txtPrecio = itemView.findViewById(R.id.txtPrecioProducto);
            txtStock = itemView.findViewById(R.id.txtStockProducto);
            txtCantidad = itemView.findViewById(R.id.txtCantidad);
            btnDisminuir = itemView.findViewById(R.id.btnDisminuir);
            btnAumentar = itemView.findViewById(R.id.btnAumentar);
            btnAgregarCarrito = itemView.findViewById(R.id.btnAgregarCarrito);
        }
    }
}
