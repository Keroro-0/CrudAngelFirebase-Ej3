package com.example.crudangelfirebase;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

// 1. @Entity: Le decimos a Room que esta clase será una tabla en la base de datos local
@Entity(tableName = "tabla_videojuegos")
public class Videojuego implements Serializable {

    // 2. @PrimaryKey: Marcamos el ID como la llave primaria de la tabla local.
    // @NonNull: Room necesita que la llave nunca sea nula.
    @PrimaryKey
    @NonNull
    private String id;

    private String titulo;
    private double precio;
    private String urlFoto;

    // 3. Constructor vacío: Sigue siendo obligatorio para que Firebase funcione
    public Videojuego() {}

    // Constructor con parámetros para nuestro uso manual
    public Videojuego(@NonNull String id, String titulo, double precio, String urlFoto) {
        this.id = id;
        this.titulo = titulo;
        this.precio = precio;
        this.urlFoto = urlFoto;
    }

    // --- Getters y Setters (Necesarios para que Room y Firebase lean los datos) ---

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getUrlFoto() { return urlFoto; }
    public void setUrlFoto(String urlFoto) { this.urlFoto = urlFoto; }
}