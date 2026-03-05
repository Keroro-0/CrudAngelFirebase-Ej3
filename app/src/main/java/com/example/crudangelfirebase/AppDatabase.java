package com.example.crudangelfirebase;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// 1. @Database: Definimos qué tablas tiene la BD (Videojuego) y la versión
@Database(entities = {Videojuego.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    // 2. Exponemos el DAO para que la app pueda usar los comandos SQL
    public abstract VideojuegoDao videojuegoDao();

    // 3. PATRÓN SINGLETON: Variable estática para guardar la única instancia
    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    // 4. Creamos la base de datos físicamente en el móvil
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "db_videojuegos")
                            .allowMainThreadQueries()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}