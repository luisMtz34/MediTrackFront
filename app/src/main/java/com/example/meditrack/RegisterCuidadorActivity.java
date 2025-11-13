package com.example.meditrack;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.auth0.android.jwt.JWT;
import com.example.meditrack.dto.paciente.cuidador.RequestCuidadorDto;
import com.example.meditrack.dto.paciente.cuidador.ResponseCuidadorDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.models.UserLoginRequest;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterCuidadorActivity extends Activity {
    private EditText etName, etphoneNumber, etPassword;
    private Button btnRegister;
    private TextView tvLoginLink;
    private MedicineApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_cuidador); // usa tu XML actual

        // Referencias UI
        etName = findViewById(R.id.etNameCuidador);
        etphoneNumber = findViewById(R.id.etTelefonoCuidador);
        etPassword = findViewById(R.id.etPasswordCuidador);
        btnRegister = findViewById(R.id.btnAddCuidador);
        tvLoginLink = findViewById(R.id.tvIniciarSesionCuidador);

        // Instancia de la API
        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        // Botón de registro
        btnRegister.setOnClickListener(v -> registrarCuidador());

        // Link para ir al login
        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        ShapeableImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Esto cierra la actividad actual y vuelve a la anterior
                finish();
            }
        });

    }

    private void registrarCuidador() {
        String nombre = etName.getText().toString().trim();
        String correo = etphoneNumber.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestCuidadorDto request = new RequestCuidadorDto(nombre, correo, password);

        // Llamada a la API
        api.registrarCuidador(request).enqueue(new Callback<ResponseCuidadorDto>() {
            @Override
            public void onResponse(Call<ResponseCuidadorDto> call, Response<ResponseCuidadorDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(RegisterCuidadorActivity.this, "Registro exitoso ✅", Toast.LENGTH_SHORT).show();
                    // Login automático
                    loginAfterRegister(correo, password);
                } else {
                    Toast.makeText(RegisterCuidadorActivity.this, "Error al registrar: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseCuidadorDto> call, Throwable t) {
                Toast.makeText(RegisterCuidadorActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loginAfterRegister(String phoneNumber, String password) {
        UserLoginRequest loginRequest = new UserLoginRequest(phoneNumber, password);

        api.login(loginRequest).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, String> tokens = response.body();
                    String accessToken = tokens.get("accessToken");
                    String refreshToken = tokens.get("refreshToken");

                    // Guardar tokens
                    TokenManager tokenManager = new TokenManager(RegisterCuidadorActivity.this);
                    tokenManager.saveTokens(accessToken, refreshToken);

                    // Obtener nombre del JWT
                    JWT jwt = new JWT(accessToken);
                    String firstName = jwt.getClaim("name").asString().split(" ")[0];

                    // Redirigir al Home
                    Intent intent = new Intent(RegisterCuidadorActivity.this, HomeCuidadorActivity.class);
                    intent.putExtra("nombreUsuario", firstName);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RegisterCuidadorActivity.this, "Error en login automático", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(RegisterCuidadorActivity.this, "Error de conexión en login automático", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
