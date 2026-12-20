
package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

public class Producto {

    private int id;
    private String nombre;
    private String descripcion;
    private String categoria;
    private double precio;
    private int stock;

    @SerializedName("imagen_url")
    private String imagenUrl;

    public Producto(int id, String nombre, String descripcion,
                    String categoria, double precio, int stock,
                    String imagenUrl) {

        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.imagenUrl = imagenUrl;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}
