package com.example.meditrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.dto.paciente.medicina.RequestMedicinaDto;
import com.example.meditrack.dto.paciente.medicina.ResponseMedicinaDto;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistrarMedicinaActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etForma, etFechaExpiracion;
    private MedicineApi api;
    private Calendar selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_medicina);

        etNombre = findViewById(R.id.etNombreMedicina);
        etForma = findViewById(R.id.etFormaDosificacion);
        etFechaExpiracion = findViewById(R.id.etFechaExpiracion);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        // Selector de fecha
        etFechaExpiracion.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            new android.app.DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        selectedDate = Calendar.getInstance();
                        selectedDate.set(selectedYear, selectedMonth, selectedDay);
                        String fecha = String.format(Locale.getDefault(),
                                "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                        etFechaExpiracion.setText(fecha);
                    },
                    year, month, day
            ).show();
        });

        findViewById(R.id.btnRegistrarMedicina).setOnClickListener(v -> obtenerPacienteYRegistrar());
    }

    // 🔹 Paso 1: obtener pacienteId desde backend
    private void obtenerPacienteYRegistrar() {
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        String accessToken = prefs.getString("accessToken", null);

        if (accessToken == null) {
            Toast.makeText(this, "Token no encontrado. Inicia sesión nuevamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        api.obtenerMisDatos("Bearer " + accessToken).enqueue(new Callback<ResponsePacienteDto>() {
            @Override
            public void onResponse(Call<ResponsePacienteDto> call, Response<ResponsePacienteDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Long pacienteId = response.body().getId();

                    // Guardar pacienteId
                    SharedPreferences userPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                    userPrefs.edit().putLong("pacienteId", pacienteId).apply();

                    // Paso 2: registrar medicina
                    registrarMedicina(pacienteId);

                } else {
                    Toast.makeText(RegistrarMedicinaActivity.this, "Error al obtener datos del paciente", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponsePacienteDto> call, Throwable t) {
                Toast.makeText(RegistrarMedicinaActivity.this, "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    // 🔹 Paso 2: registrar medicina
    private void registrarMedicina(Long pacienteId) {
        String nombre = etNombre.getText().toString().trim();
        String forma = etForma.getText().toString().trim();
        String fechaTexto = etFechaExpiracion.getText().toString().trim();

        if (nombre.isEmpty() || forma.isEmpty() || fechaTexto.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Formato de fecha
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date parsedDate = inputFormat.parse(fechaTexto);
            String fechaFormateada = outputFormat.format(parsedDate);

            RequestMedicinaDto request = new RequestMedicinaDto(
                    nombre,
                    forma,
                    fechaFormateada,
                    pacienteId
            );

            api.registrarMedicina(request).enqueue(new Callback<ResponseMedicinaDto>() {
                @Override
                public void onResponse(Call<ResponseMedicinaDto> call, Response<ResponseMedicinaDto> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(RegistrarMedicinaActivity.this, "✅ Medicina registrada correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(RegistrarMedicinaActivity.this, "⚠️ Error al registrar: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseMedicinaDto> call, Throwable t) {
                    Toast.makeText(RegistrarMedicinaActivity.this, "❌ Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al procesar la fecha", Toast.LENGTH_SHORT).show();
        }
    }
}
