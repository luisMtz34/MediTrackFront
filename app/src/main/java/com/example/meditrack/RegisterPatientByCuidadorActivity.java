package com.example.meditrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.dto.paciente.paciente.RequestPacienteDto;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterPatientByCuidadorActivity extends AppCompatActivity {

    private EditText etNombre, etTelefono, etPassword;
    private Button btnRegistrar;
    private MedicineApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_patient_by_cuidador); // tu nuevo XML

        // Vincular vistas del nuevo layout
        etNombre = findViewById(R.id.etName);
        etTelefono = findViewById(R.id.etTelefonoRegister);
        etPassword = findViewById(R.id.etPassword);
        btnRegistrar = findViewById(R.id.btnAddPatient);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        btnRegistrar.setOnClickListener(v -> registrarPaciente());
    }



    private void registrarPaciente() {

        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (nombre.isEmpty() || telefono.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        TokenManager tm = new TokenManager(this);
        String token = tm.getAccessToken();

        RequestPacienteDto dto = new RequestPacienteDto(nombre, telefono, password);

        api.registrarPacienteDesdeCuidador("Bearer " + token, dto)
                .enqueue(new Callback<ResponsePacienteDto>() {
                    @Override
                    public void onResponse(Call<ResponsePacienteDto> call, Response<ResponsePacienteDto> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(RegisterPatientByCuidadorActivity.this,
                                    "Paciente registrado y vinculado",
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(RegisterPatientByCuidadorActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponsePacienteDto> call, Throwable t) {
                        Toast.makeText(RegisterPatientByCuidadorActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
