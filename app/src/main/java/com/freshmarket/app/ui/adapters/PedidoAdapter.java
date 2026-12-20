
package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.model.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    private final List<Pedido> pedidos = new ArrayList<>();
    private final OnPedidoClickListener listener;

    public interface OnPedidoClickListener {
        void onPedidoClick(Pedido pedido);
    }

    public PedidoAdapter(OnPedidoClickListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Pedido> nuevaLista) {
        pedidos.clear();

        if (nuevaLista != null) {
            pedidos.addAll(nuevaLista);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido, parent, false);

        return new PedidoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {

        Pedido pedido = pedidos.get(position);

        holder.txtId.setText("Pedido #" + pedido.getId());

        holder.txtCliente.setText("Cliente: " + pedido.getClienteNombre());

        holder.txtFecha.setText(pedido.getFechaPedido());

        holder.txtArticulos.setText(
                pedido.getNumeroArticulos() + " artículos"
        );

        holder.txtTotal.setText(String.format(
                Locale.getDefault(),
                "%.2f €",
                pedido.getTotal()
        ));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPedidoClick(pedido);
            }
        });
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {

        TextView txtId;
        TextView txtCliente;
        TextView txtFecha;
        TextView txtArticulos;
        TextView txtTotal;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);

            txtId = itemView.findViewById(R.id.txtIdPedido);
            txtCliente = itemView.findViewById(R.id.txtClientePedido);
            txtFecha = itemView.findViewById(R.id.txtFechaPedido);
            txtArticulos = itemView.findViewById(R.id.txtArticulosPedido);
            txtTotal = itemView.findViewById(R.id.txtTotalPedido);
        }
    }
}
