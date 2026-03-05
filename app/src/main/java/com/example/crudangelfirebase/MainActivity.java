package com.example.crudangelfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class MainActivity extends AppCompatActivity {

    // --- VARIABLES GLOBALES ---
    private FirebaseAuth mAuth; // El "jefe" de la autenticación de Firebase
    private GoogleSignInClient mGoogleSignInClient; // El cliente para conectar con Google
    private EditText etEmail, etPassword; // Los cuadros de texto
    private Button btnLogin, btnRegister; // Botones de acceso y registro
    private com.google.android.gms.common.SignInButton btnGoogle; // Botón especial de Google

    @Override
    protected void onStart() {
        super.onStart();
        // [AUTO-LOGIN] Cada vez que se abre la app, comprobamos si ya hay una sesión abierta
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // Si el usuario ya existe, nos saltamos el login y vamos al Home
            irAHome();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Inicializamos la herramienta de Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // 2. Vinculamos las variables con los elementos del diseño XML
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoogle = findViewById(R.id.btnGoogle);

        // 3. Configuramos el inicio de sesión con Google
        // Le pedimos a Google el "ID Token" (la llave) y su email
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // 4. Ponemos los botones a la escucha de clics
        btnLogin.setOnClickListener(v -> loginUsuario());
        btnRegister.setOnClickListener(v -> registrarUsuario());
        btnGoogle.setOnClickListener(v -> lanzarGoogle());
    }

    // --- MÉTODO 1: LOGIN CON EMAIL Y CLAVE ---
    private void loginUsuario() {
        String email = etEmail.getText().toString();
        String password = etPassword.getText().toString();

        // Si los campos no están vacíos, intentamos entrar
        if (!email.isEmpty() && !password.isEmpty()) {
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // Si los datos son correctos, entramos
                            irAHome();
                        } else {
                            // Si fallan (clave mal, no existe el usuario...), avisamos
                            Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    // --- MÉTODO 2: REGISTRO DE NUEVOS USUARIOS ---
    private void registrarUsuario() {
        String email = etEmail.getText().toString();
        String password = etPassword.getText().toString();

        // Validamos que el email no esté vacío y la clave sea segura (mínimo 6 letras)
        if (!email.isEmpty() && password.length() >= 6) {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // Se crea en Firebase y entramos directo
                            irAHome();
                        } else {
                            Toast.makeText(this, "Registro fallido", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            Toast.makeText(this, "Email vacío o clave menor a 6 caracteres", Toast.LENGTH_SHORT).show();
        }
    }

    // --- MÉTODO 3: PROCESO DE GOOGLE ---

    // Este "Launcher" se queda esperando a que el usuario elija su cuenta de Google en la ventanita
    private final ActivityResultLauncher<Intent> googleLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Si el usuario eligió una cuenta con éxito
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        // Cogemos la "llave" de Google y se la pasamos a Firebase
                        vincularConFirebase(account.getIdToken());
                    } catch (ApiException e) {
                        Log.e("AUTH", "Fallo Google", e);
                    }
                }
            }
    );

    private void lanzarGoogle() {
        // Abrimos el selector de cuentas de Google
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        googleLauncher.launch(signInIntent);
    }

    private void vincularConFirebase(String idToken) {
        // Transformamos la respuesta de Google en una "Credencial" que Firebase entienda
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        irAHome();
                    }
                });
    }

    // --- MÉTODO 4: NAVEGACIÓN ---
    private void irAHome() {
        // Saltamos a la pantalla principal de la app (HomeActivity)
        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
        startActivity(intent);
        // Usamos finish() para que si el usuario da al botón "atrás", no vuelva al login
        finish();
    }
}