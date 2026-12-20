package com.freshmarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.Producto;

import java.util.ArrayList;

public class CarritoDAO {

    private final FreshMarketDbHelper dbHelper;

    public CarritoDAO(Context context) {
        dbHelper = new FreshMarketDbHelper(context);
    }

    // Añadir producto al carrito.
    // Si ya existe, aumenta su cantidad.
    public boolean agregarProducto(Producto producto, int cantidad) {

        if (producto == null || cantidad < 1) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_CARRITO,
                new String[]{FreshMarketDbHelper.COLUMN_CANTIDAD},
                FreshMarketDbHelper.COLUMN_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(producto.getId())},
                null, null, null
        );

        try {
            if (cursor.moveToFirst()) {

                int cantidadActual = cursor.getInt(0);

                ContentValues values = new ContentValues();
                values.put(
                        FreshMarketDbHelper.COLUMN_CANTIDAD,
                        cantidadActual + cantidad
                );

                db.update(
                        FreshMarketDbHelper.TABLE_CARRITO,
                        values,
                        FreshMarketDbHelper.COLUMN_PRODUCTO_ID + " = ?",
                        new String[]{String.valueOf(producto.getId())}
                );

            } else {

                ContentValues values = new ContentValues();

                values.put(FreshMarketDbHelper.COLUMN_PRODUCTO_ID, producto.getId());
                values.put(FreshMarketDbHelper.COLUMN_NOMBRE, producto.getNombre());
                values.put(FreshMarketDbHelper.COLUMN_PRECIO, producto.getPrecio());
                values.put(FreshMarketDbHelper.COLUMN_CANTIDAD, cantidad);
                values.put(FreshMarketDbHelper.COLUMN_IMAGEN_URL, producto.getImagenUrl());

                db.insert(
                        FreshMarketDbHelper.TABLE_CARRITO,
                        null,
                        values
                );
            }

            return true;

        } finally {
            cursor.close();
        }
    }

    // Obtener todos los productos del carrito.
    public ArrayList<ItemCarrito> obtenerCarrito() {

        ArrayList<ItemCarrito> lista = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_CARRITO,
                null,
                null,
                null,
                null,
                null,
                FreshMarketDbHelper.COLUMN_NOMBRE + " ASC"
        );

        try {
            while (cursor.moveToNext()) {

                int productoId = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                FreshMarketDbHelper.COLUMN_PRODUCTO_ID
                        )
                );

                String nombre = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                FreshMarketDbHelper.COLUMN_NOMBRE
                        )
                );

                double precio = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                FreshMarketDbHelper.COLUMN_PRECIO
                        )
                );

                int cantidad = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                FreshMarketDbHelper.COLUMN_CANTIDAD
                        )
                );

                String imagenUrl = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                FreshMarketDbHelper.COLUMN_IMAGEN_URL
                        )
                );

                lista.add(new ItemCarrito(
                        productoId,
                        nombre,
                        precio,
                        cantidad,
                        imagenUrl
                ));
            }

        } finally {
            cursor.close();
        }

        return lista;
    }

    // Cambiar la cantidad de un producto.
    public boolean actualizarCantidad(int productoId, int cantidad) {

        if (cantidad < 1) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(FreshMarketDbHelper.COLUMN_CANTIDAD, cantidad);

        int filas = db.update(
                FreshMarketDbHelper.TABLE_CARRITO,
                values,
                FreshMarketDbHelper.COLUMN_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );

        return filas > 0;
    }

    // Eliminar un producto del carrito.
    public boolean eliminarProducto(int productoId) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int filas = db.delete(
                FreshMarketDbHelper.TABLE_CARRITO,
                FreshMarketDbHelper.COLUMN_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );

        return filas > 0;
    }

    // Vaciar todo el carrito.
    public void vaciarCarrito() {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.delete(
                FreshMarketDbHelper.TABLE_CARRITO,
                null,
                null
        );
    }

    // Calcular el importe total del carrito.
    public double calcularSubtotal() {

        double subtotal = 0;

        ArrayList<ItemCarrito> lista = obtenerCarrito();

        for (ItemCarrito item : lista) {
            subtotal += item.getSubtotal();
        }

        return subtotal;
    }

    // Cerrar la conexión con SQLite.
    public void cerrar() {
        dbHelper.close();
    }
}
