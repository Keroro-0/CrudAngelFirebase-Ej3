package com.example.crudangelfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    // --- VARIABLES ---
    private DatabaseReference mDatabase;
    private RecyclerView recyclerView;
    private VideojuegoAdapter adapter;
    private List<Videojuego> listaCompleta;
    private List<Videojuego> listaFiltrada;
    private EditText etBuscar;
    private ValueEventListener firebaseListener;

    // --- VARIABLE DE ROOM ---
    private AppDatabase dbLocal; // Instancia de la base de datos local

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Inicializamos Room
        dbLocal = AppDatabase.getInstance(this);

        listaCompleta = new ArrayList<>();
        listaFiltrada = new ArrayList<>();
        mDatabase = FirebaseDatabase.getInstance().getReference("videojuegos");

        etBuscar = findViewById(R.id.etBuscar);
        recyclerView = findViewById(R.id.rvVideojuegos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VideojuegoAdapter(listaFiltrada);
        recyclerView.setAdapter(adapter);

        // --- BOTÓN CERRAR SESIÓN ---
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            if (mDatabase != null && firebaseListener != null) {
                mDatabase.removeEventListener(firebaseListener);
            }
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(HomeActivity.this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });

        // --- BOTÓN AÑADIR NUEVO ---
        findViewById(R.id.btnNuevo).setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, InsertEditActivity.class);
            startActivity(i);
        });

        // --- LÓGICA DEL BUSCADOR ---
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrar(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 2. Ejecutar carga de datos
        leerDatosDeFirebase();
    }

    private void filtrar(String texto) {
        listaFiltrada.clear();
        for (Videojuego juego : listaCompleta) {
            if (juego.getTitulo().toLowerCase().contains(texto.toLowerCase())) {
                listaFiltrada.add(juego);
            }
        }
        adapter.notifyDataSetChanged();
    }

    // MÉTODO CON SINCRONIZACIÓN FIREBASE -> ROOM
    private void leerDatosDeFirebase() {
        firebaseListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaCompleta.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Videojuego juego = data.getValue(Videojuego.class);
                    if (juego != null) listaCompleta.add(juego);
                }

                // Sincronizamos con Room en un hilo secundario
                actualizarCopiaLocal(new ArrayList<>(listaCompleta));

                filtrar(etBuscar.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Si falla Firebase (offline), cargamos desde Room automáticamente
                cargarDesdeRoom();
                Toast.makeText(HomeActivity.this, "Cargando datos locales (Sin conexión)", Toast.LENGTH_SHORT).show();
            }
        };
        mDatabase.addValueEventListener(firebaseListener);
    }

    // --- MÉTODOS DE APOYO PARA ROOM ---

    private void actualizarCopiaLocal(List<Videojuego> juegos) {
        // Ejecutamos en un hilo para no bloquear la interfaz
        new Thread(() -> {
            dbLocal.videojuegoDao().borrarTodo(); // Limpiamos caché antigua
            dbLocal.videojuegoDao().insertarLista(juegos); // Guardamos copia fresca
        }).start();
    }

    private void cargarDesdeRoom() {
        new Thread(() -> {
            // Leemos de la base de datos SQLite del móvil
            List<Videojuego> juegosLocal = dbLocal.videojuegoDao().obtenerTodos();

            // Volvemos al hilo principal para mostrar los datos
            runOnUiThread(() -> {
                listaCompleta.clear();
                listaCompleta.addAll(juegosLocal);
                filtrar(etBuscar.getText().toString());
            });
        }).start();
    }
}