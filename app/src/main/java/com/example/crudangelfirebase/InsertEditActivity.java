package com.example.crudangelfirebase;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class InsertEditActivity extends AppCompatActivity {

    private EditText etId, etTitulo, etPrecio, etFoto;
    private Button btnGuardar;
    private DatabaseReference mDatabase;
    private boolean esEdicion = false;

    // --- VARIABLE DE ROOM ---
    private AppDatabase dbLocal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insert_edit);

        // 1. Inicializamos Firebase y Room
        mDatabase = FirebaseDatabase.getInstance().getReference("videojuegos");
        dbLocal = AppDatabase.getInstance(this);

        etId = findViewById(R.id.etId);
        etTitulo = findViewById(R.id.etTitulo);
        etPrecio = findViewById(R.id.etPrecio);
        etFoto = findViewById(R.id.etFoto);
        btnGuardar = findViewById(R.id.btnGuardar);

        Videojuego juegoRecibido = (Videojuego) getIntent().getSerializableExtra("videojuego");

        if (juegoRecibido != null) {
            esEdicion = true;
            rellenarCampos(juegoRecibido);
            btnGuardar.setText("Actualizar Videojuego");
        }

        btnGuardar.setOnClickListener(v -> guardarVideojuego());
    }

    private void rellenarCampos(Videojuego v) {
        etId.setText(v.getId());
        etId.setEnabled(false);
        etTitulo.setText(v.getTitulo());
        etPrecio.setText(String.valueOf(v.getPrecio()));
        etFoto.setText(v.getUrlFoto());
    }

    private void guardarVideojuego() {
        String id = etId.getText().toString().trim();
        String titulo = etTitulo.getText().toString().trim();
        String precioStr = etPrecio.getText().toString().trim();
        String foto = etFoto.getText().toString().trim();

        if (id.isEmpty() || titulo.isEmpty() || precioStr.isEmpty()) {
            Toast.makeText(this, "Rellena los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Precio no válido", Toast.LENGTH_SHORT).show();
            return;
        }

        Videojuego juego = new Videojuego(id, titulo, precio, foto);

        // --- PASO 1: GUARDAR EN FIREBASE ---
        mDatabase.child(id).setValue(juego)
                .addOnSuccessListener(aVoid -> {

                    // --- PASO 2: SI FIREBASE OK, GUARDAR EN ROOM ---
                    guardarEnRoom(juego);

                    String msg = esEdicion ? "Actualizado correctamente" : "Guardado correctamente";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error en Firebase: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // MÉTODO PARA SINCRONIZAR CON LA BASE DE DATOS LOCAL
    private void guardarEnRoom(Videojuego juego) {
        new Thread(() -> {
            // Preparamos una lista con el juego (nuestro DAO acepta listas)
            List<Videojuego> lista = new ArrayList<>();
            lista.add(juego);

            // Insertamos en Room. Como pusimos OnConflictStrategy.REPLACE en el DAO,
            // si el ID ya existe, Room lo actualizará automáticamente.
            dbLocal.videojuegoDao().insertarLista(lista);
        }).start();
    }
}