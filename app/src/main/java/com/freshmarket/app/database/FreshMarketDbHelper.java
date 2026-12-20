package com.freshmarket.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FreshMarketDbHelper extends SQLiteOpenHelper {

    // Nombre y versión de la base de datos
    private static final String DATABASE_NAME = "freshmarket_local.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla del carrito
    public static final String TABLE_CARRITO = "carrito_local";

    // Columnas
    public static final String COLUMN_ID_LOCAL = "id_local";
    public static final String COLUMN_PRODUCTO_ID = "producto_id";
    public static final String COLUMN_NOMBRE = "nombre";
    public static final String COLUMN_PRECIO = "precio";
    public static final String COLUMN_CANTIDAD = "cantidad";
    public static final String COLUMN_IMAGEN_URL = "imagen_url";

    // Constructor
    public FreshMarketDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Crear las tablas
    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_CARRITO_TABLE = "CREATE TABLE "
                + TABLE_CARRITO + " ("
                + COLUMN_ID_LOCAL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_PRODUCTO_ID + " INTEGER UNIQUE NOT NULL, "
                + COLUMN_NOMBRE + " TEXT NOT NULL, "
                + COLUMN_PRECIO + " REAL NOT NULL, "
                + COLUMN_CANTIDAD + " INTEGER NOT NULL DEFAULT 1, "
                + COLUMN_IMAGEN_URL + " TEXT"
                + ")";

        db.execSQL(CREATE_CARRITO_TABLE);
    }

    // Actualizar la estructura de la base de datos
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Aquí añadiremos futuras migraciones si cambia la estructura.
    }
}
