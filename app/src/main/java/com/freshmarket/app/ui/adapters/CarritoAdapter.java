
package com.freshmarket.app.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDAO;
import com.freshmarket.app.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    public interface CarritoListener {
        void onCarritoActualizado();
    }

    private final Context context;
    private final CarritoDAO carritoDAO;
    private final CarritoListener listener;
    private final List<ItemCarrito> productos;

    public CarritoAdapter(Context context, CarritoDAO carritoDAO,
                          CarritoListener listener) {
        this.context = context;
        this.carritoDAO = carritoDAO;
        this.listener = listener;
        this.productos = new ArrayList<>();
    }

    public void actualizarLista(List<ItemCarrito> nuevaLista) {
        productos.clear();
        productos.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(context)
                .inflate(R.layout.item_carrito, parent, false);
        return new CarritoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito producto = productos.get(position);

        holder.txtNombre.setText(producto.getNombre());

        holder.txtPrecio.setText(context.getString(
                R.string.precio_unidad_carrito,
                producto.getPrecio()
        ));

        holder.txtCantidad.setText(String.valueOf(producto.getCantidad()));

        holder.txtSubtotal.setText(context.getString(
                R.string.subtotal_carrito,
                producto.getSubtotal()
        ));

        Glide.with(context)
                .load(producto.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.imgProducto);

        holder.btnMas.setOnClickListener(v -> {
            carritoDAO.actualizarCantidad(
                    producto.getProductoId(),
                    producto.getCantidad() + 1
            );
            listener.onCarritoActualizado();
        });

        holder.btnMenos.setOnClickListener(v -> {
            if (producto.getCantidad() > 1) {
                carritoDAO.actualizarCantidad(
                        producto.getProductoId(),
                        producto.getCantidad() - 1
                );
                listener.onCarritoActualizado();
            }
        });

        holder.btnEliminar.setOnClickListener(v -> {
            carritoDAO.eliminarProducto(producto.getProductoId());
            listener.onCarritoActualizado();
        });
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProducto;
        TextView txtNombre, txtPrecio, txtSubtotal, txtCantidad;
        Button btnMas, btnMenos;
        ImageButton btnEliminar;

        CarritoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgProducto = itemView.findViewById(R.id.imgProductoCarrito);
            txtNombre = itemView.findViewById(R.id.txtNombreCarrito);
            txtPrecio = itemView.findViewById(R.id.txtPrecioCarrito);
            txtSubtotal = itemView.findViewById(R.id.txtSubtotalCarrito);
            txtCantidad = itemView.findViewById(R.id.txtCantidadCarrito);
            btnMas = itemView.findViewById(R.id.btnMasCarrito);
            btnMenos = itemView.findViewById(R.id.btnMenosCarrito);
            btnEliminar = itemView.findViewById(R.id.btnEliminarCarrito);
        }
    }
}
