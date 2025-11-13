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
import com.example.meditrack.dto.paciente.paciente.RequestPacienteDto;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.models.UserLoginRequest;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterPatientActivity extends Activity {
    private EditText etName, etphoneNumber, etPassword;
    private Button btnAddPatient;
    private MedicineApi api;

    private  String nameText;

    TextView tvIniciar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_patient);

        etName = findViewById(R.id.etName);
        etphoneNumber = findViewById(R.id.etTelefonoRegister);
        etPassword = findViewById(R.id.etPassword);
        btnAddPatient = findViewById(R.id.btnAddPatient);
        tvIniciar = findViewById(R.id.tvIniciarSesion);
        tvIniciar.setOnClickListener(v ->{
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


        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        btnAddPatient.setOnClickListener(v -> registrarPaciente());
    }

    private void registrarPaciente() {
        String nombre = etName.getText().toString().trim();
        String correo = etphoneNumber.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestPacienteDto request = new RequestPacienteDto(nombre, correo, password);

        // 1️⃣ Registrar paciente
        Call<ResponsePacienteDto> call = api.registrarPaciente(request);
        call.enqueue(new Callback<ResponsePacienteDto>() {
            @Override
            public void onResponse(Call<ResponsePacienteDto> call, Response<ResponsePacienteDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(RegisterPatientActivity.this, "Registro exitoso ✅", Toast.LENGTH_SHORT).show();

                    // 2️⃣ Login automático para obtener tokens
                    loginAfterRegister(correo, password);

                } else {
                    Toast.makeText(RegisterPatientActivity.this, "Error al registrar: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponsePacienteDto> call, Throwable t) {
                Toast.makeText(RegisterPatientActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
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
                    TokenManager tokenManager = new TokenManager(RegisterPatientActivity.this);
                    tokenManager.saveTokens(accessToken, refreshToken);

                    // Obtener nombre desde JWT
                    JWT jwt = new JWT(accessToken);
                    String firstName = jwt.getClaim("name").asString().split(" ")[0];

                    // Ir a Home
                    Intent intent = new Intent(RegisterPatientActivity.this, HomeActivity.class);
                    intent.putExtra("nombreUsuario", firstName);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RegisterPatientActivity.this, "Error en login automático", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(RegisterPatientActivity.this, "Error de conexión en login automático", Toast.LENGTH_SHORT).show();
            }
        });
    }


}
