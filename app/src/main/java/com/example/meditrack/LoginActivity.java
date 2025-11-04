package com.example.meditrack;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import com.auth0.android.jwt.JWT;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.models.UserLoginRequest;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etCorreo, etPassword;
    private Button btnIngresar;
    private MedicineApi apiService;

    TextView tvRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        tvRegistrar = findViewById(R.id.tvRegistro);

        tvRegistrar.setOnClickListener(v -> {
            String[] opciones = {"Paciente", "Cuidador"};

            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.select_dialog_item, opciones) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    TextView text = view.findViewById(android.R.id.text1);
                    text.setTextColor(Color.parseColor("#5063C8")); // opciones en azul
                    text.setTextSize(18);
                    return view;
                }
            };

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Selecciona tu tipo de usuario")
                    .setBackground(new ColorDrawable(Color.WHITE)) // fondo blanco
                    .setAdapter(adapter, (dialog, which) -> {
                        if (which == 0) {
                            startActivity(new Intent(this, RegisterPatientActivity.class));
                        } else {
                            startActivity(new Intent(this, RegisterCuidadorActivity.class));
                        }
                    })
                    .show();
        });

        // Inicializa Retrofit
        apiService = RetrofitCliente.getClient(this).create(MedicineApi.class);

        btnIngresar.setOnClickListener(v -> {
            String email = etCorreo.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            login(email, password);
        });
    }

    private void login(String email, String password) {
        UserLoginRequest request = new UserLoginRequest(email, password);

        Call<Map<String, String>> call = apiService.login(request);

        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, String> tokens = response.body();
                    String accessToken = tokens.get("accessToken");
                    String refreshToken = tokens.get("refreshToken");

                    JWT jwt = new JWT(accessToken);
                    String nombre = jwt.getClaim("name").asString();
                    String rol = jwt.getClaim("rol").asString(); // Paciente o Cuidador
                    String correo = jwt.getClaim("sub").asString();

                    // Guardar tokens
                    TokenManager tokenManager = new TokenManager(LoginActivity.this);
                    tokenManager.saveTokens(accessToken, refreshToken);

                    Toast.makeText(LoginActivity.this, "Inicio exitoso ✅", Toast.LENGTH_SHORT).show();

                    Intent intent;
                    if ("CUIDADOR".equalsIgnoreCase(rol)) {
                        intent = new Intent(LoginActivity.this, HomeCuidadorActivity.class);
                    } else {
                        intent = new Intent(LoginActivity.this, HomeActivity.class);
                    }
                    intent.putExtra("nombreUsuario", nombre);
                    intent.putExtra("rolUsuario", rol);
                    startActivity(intent);
                    finish();

                    // También puedes guardar tokens en SharedPreferences
                    getSharedPreferences("auth", MODE_PRIVATE)
                            .edit()
                            .putString("accessToken", accessToken)
                            .putString("refreshToken", refreshToken)
                            .apply();

                } else {
                    Toast.makeText(LoginActivity.this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                }
            }


            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
