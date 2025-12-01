package com.example.meditrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.dto.paciente.paciente.ResponsePacientePerfilDto;
import com.example.meditrack.dto.paciente.paciente.UpdatePacientePerfilDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;

import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditPacienteActivity extends AppCompatActivity {

    private EditText etNombre, etEdad, etCurp, etEnfermedades, etPassword;
    private Button btnGuardar, btnDesvincular;

    private MedicineApi api;
    private String token;
    private Long pacienteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_paciente);

        // IDs corregidos
        etNombre = findViewById(R.id.etNombrePerfil);
        etEdad = findViewById(R.id.etEdadPerfil);
        etCurp = findViewById(R.id.etCurpPerfil);
        etEnfermedades = findViewById(R.id.etEnfermedadesPerfil);
        etPassword = findViewById(R.id.etPasswordPerfil);
        btnGuardar = findViewById(R.id.btnGuardarPerfil);
        btnDesvincular = findViewById(R.id.btnDesvincularPaciente);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);
        token = new TokenManager(this).getAccessToken();

        pacienteId = getIntent().getLongExtra("pacienteId", -1);

        if (pacienteId == -1) {
            Toast.makeText(this, "Paciente inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarDatos();

        btnGuardar.setOnClickListener(v -> actualizarDatos());

        Button btnDesvincular = findViewById(R.id.btnDesvincularPaciente);

        btnDesvincular.setOnClickListener(v -> {
            api.desvincularPaciente("Bearer " + token, pacienteId)
                    .enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(EditPacienteActivity.this, "Paciente desvinculado", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(EditPacienteActivity.this, "Error al desvincular", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(EditPacienteActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

    }


    private void cargarDatos() {
        api.obtenerPacientePorId("Bearer " + token, pacienteId)
                .enqueue(new Callback<ResponsePacientePerfilDto>() {
                    @Override
                    public void onResponse(Call<ResponsePacientePerfilDto> call,
                                           Response<ResponsePacientePerfilDto> response) {

                        if (response.isSuccessful() && response.body() != null) {
                            ResponsePacientePerfilDto p = response.body();
                            etNombre.setText(p.getName());
                            etEdad.setText(p.getEdad() != null ? p.getEdad().toString() : "");
                            etCurp.setText(p.getCurp());
                            etEnfermedades.setText(
                                    p.getEnfermedadesCronicas() != null ?
                                            String.join(", ", p.getEnfermedadesCronicas()) : ""
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponsePacientePerfilDto> call, Throwable t) {
                        Toast.makeText(EditPacienteActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void actualizarDatos() {

        UpdatePacientePerfilDto dto = new UpdatePacientePerfilDto();
        dto.setNombre(etNombre.getText().toString());
        dto.setCurp(etCurp.getText().toString());

        if (!etEdad.getText().toString().isEmpty())
            dto.setEdad(Integer.parseInt(etEdad.getText().toString()));

        if (!etPassword.getText().toString().isEmpty())
            dto.setPassword(etPassword.getText().toString());

        List<String> enfermedades = Arrays.asList(etEnfermedades.getText().toString().split(","));
        dto.setEnfermedadesCronicas(enfermedades);

        api.actualizarPerfilPaciente("Bearer " + token, pacienteId, dto)
                .enqueue(new Callback<ResponsePacientePerfilDto>() {
                    @Override
                    public void onResponse(Call<ResponsePacientePerfilDto> call,
                                           Response<ResponsePacientePerfilDto> response) {

                        if (response.isSuccessful()) {
                            Toast.makeText(EditPacienteActivity.this, "Paciente actualizado", Toast.LENGTH_SHORT).show();
                            finish(); // volver a la lista
                        } else {
                            Toast.makeText(EditPacienteActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponsePacientePerfilDto> call, Throwable t) {
                        Toast.makeText(EditPacienteActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


}