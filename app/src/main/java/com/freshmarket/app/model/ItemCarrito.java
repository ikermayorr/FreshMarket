package com.freshmarket.app.model;

public class ItemCarrito {

    private int productoId;
    private String nombre;
    private double precio;
    private int cantidad;
    private String imagenUrl;

    public ItemCarrito(int productoId, String nombre,
                       double precio, int cantidad,
                       String imagenUrl) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenUrl = imagenUrl;
    }

    public int getProductoId() {
        return productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public double getSubtotal() {
        return precio * cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad >= 1) {
            this.cantidad = cantidad;
        }
    }

    public void aumentarCantidad() {
        cantidad++;
    }

    public void disminuirCantidad() {
        if (cantidad > 1) {
            cantidad--;
        }
    }
}
