package com.freshmarket.app.model;

public class Pedido {

    private int id;
    private String clienteNombre;
    private String direccion;
    private double total;
    private String fechaPedido;
    private int numeroArticulos;

    public Pedido(int id, String clienteNombre,
                  String direccion, double total,
                  String fechaPedido, int numeroArticulos) {
        this.id = id;
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        this.fechaPedido = fechaPedido;
        this.numeroArticulos = numeroArticulos;
    }

    public int getId() {
        return id;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public double getTotal() {
        return total;
    }

    public String getFechaPedido() {
        return fechaPedido;
    }

    public int getNumeroArticulos() {
        return numeroArticulos;
    }
}
