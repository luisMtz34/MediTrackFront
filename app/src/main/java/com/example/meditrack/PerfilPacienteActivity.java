package com.example.meditrack;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.dto.paciente.paciente.ResponsePacientePerfilDto;
import com.example.meditrack.dto.paciente.paciente.UpdatePacientePerfilDto;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;

import java.util.Arrays;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilPacienteActivity extends AppCompatActivity {

    private EditText etNombre, etEdad, etCurp, etEnfermedades, etPassword;
    private Button btnGuardar;
    private MedicineApi api;
    private Long pacienteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil_paciente);

        etNombre = findViewById(R.id.etNombrePerfil);
        etEdad = findViewById(R.id.etEdadPerfil);
        etCurp = findViewById(R.id.etCurpPerfil);
        etEnfermedades = findViewById(R.id.etEnfermedadesPerfil);
        etPassword = findViewById(R.id.etPasswordPerfil);
        btnGuardar = findViewById(R.id.btnGuardarPerfil);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        TokenManager tokenManager = new TokenManager(this);
        String accessToken = tokenManager.getAccessToken();

        if (accessToken != null) {
            cargarDatos();
        }

        btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    private void cargarDatos() {

        api.obtenerPerfil().enqueue(new Callback<ResponsePacientePerfilDto>() {
            @Override
            public void onResponse(Call<ResponsePacientePerfilDto> call, Response<ResponsePacientePerfilDto> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(PerfilPacienteActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                    return;
                }

                ResponsePacientePerfilDto paciente = response.body();

                pacienteId = paciente.getId();

                if (paciente.getName() != null) etNombre.setText(paciente.getName());
                if (paciente.getEdad() != null) etEdad.setText(String.valueOf(paciente.getEdad()));
                if (paciente.getCurp() != null) etCurp.setText(paciente.getCurp());

                if (paciente.getEnfermedadesCronicas() != null && !paciente.getEnfermedadesCronicas().isEmpty()) {
                    etEnfermedades.setText(TextUtils.join(",", paciente.getEnfermedadesCronicas()));
                } else {
                    etEnfermedades.setText("");
                }
            }

            @Override
            public void onFailure(Call<ResponsePacientePerfilDto> call, Throwable t) {
                Toast.makeText(PerfilPacienteActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }



    private void guardarCambios() {
        String nombre = etNombre.getText().toString();
        String pass = etPassword.getText().toString();
        Integer edad = etEdad.getText().toString().isEmpty() ? null : Integer.valueOf(etEdad.getText().toString());
        String curp = etCurp.getText().toString();

        String enfermedadesTexto = etEnfermedades.getText().toString();
        java.util.List<String> enfermedades = Arrays.asList(enfermedadesTexto.split(","));

        UpdatePacientePerfilDto dto = new UpdatePacientePerfilDto(
                nombre,
                pass.isEmpty() ? null : pass,
                edad,
                curp,
                enfermedades
        );

        api.actualizarPerfilPaciente(pacienteId, dto).enqueue(new Callback<ResponsePacienteDto>() {
            @Override
            public void onResponse(Call<ResponsePacienteDto> call, Response<ResponsePacienteDto> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(PerfilPacienteActivity.this, "Datos actualizados", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(PerfilPacienteActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponsePacienteDto> call, Throwable t) {
                Toast.makeText(PerfilPacienteActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
