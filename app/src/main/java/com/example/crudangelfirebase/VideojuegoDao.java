package com.example.crudangelfirebase;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

// 1. @Dao: Le dice a Room que esta interfaz contiene las consultas a la base de datos
@Dao
public interface VideojuegoDao {

    // 2. OBTENER TODO: Seleccionamos todos los juegos de la tabla local
    @Query("SELECT * FROM tabla_videojuegos")
    List<Videojuego> obtenerTodos();

    // 3. INSERTAR: Guardamos una lista de juegos en local.
    // OnConflictStrategy.REPLACE: Si el ID ya existe, lo sobrescribe con los datos nuevos (Sincronización)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertarLista(List<Videojuego> lista);

    // 4. ELIMINAR UNO: Borra un juego específico de la base de datos local
    @Query("DELETE FROM tabla_videojuegos WHERE id = :idRecibido")
    void eliminarPorId(String idRecibido);

    // 5. LIMPIAR TABLA: Borra todo el contenido (útil antes de una sincronización completa)
    @Query("DELETE FROM tabla_videojuegos")
    void borrarTodo();
}