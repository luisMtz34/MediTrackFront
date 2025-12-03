package com.example.meditrack;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.alarma.AlarmReceiver;
import com.example.meditrack.dto.paciente.alarma.AlarmaRequestDto;
import com.example.meditrack.dto.paciente.alarma.AlarmaResponseDto;
import com.example.meditrack.dto.paciente.medicina.ResponseMedicinaDto;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SetAlarmaActivity extends AppCompatActivity {

    private Spinner spMedicinas;
    private List<ResponseMedicinaDto> listaMedicinas;
    private MedicineApi api;
    private Button btnSeleccionarHora, btnProgramar;
    private TextView tvHoraSeleccionada;
    private Calendar horaSeleccionada;
    private long pacienteId;

    private ListView listAlarmas;
    private List<AlarmaResponseDto> alarmasList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_alarma);

        SharedPreferences userPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        pacienteId = userPrefs.getLong("pacienteId", -1);

        spMedicinas = findViewById(R.id.spMedicinas);
        btnSeleccionarHora = findViewById(R.id.btnSeleccionarHora);
        btnProgramar = findViewById(R.id.btnProgramar);
        tvHoraSeleccionada = findViewById(R.id.tvHoraSeleccionada);
        listAlarmas = findViewById(R.id.listAlarmas);

        ShapeableImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        cargarMedicinas();
        cargarAlarmas();

        btnSeleccionarHora.setOnClickListener(v -> mostrarSelectorHora());
        btnProgramar.setOnClickListener(v -> programarAlarma());

        // Acción al tocar una alarma en la lista
        listAlarmas.setOnItemClickListener((parent, view, position, id) -> {
            AlarmaResponseDto alarma = alarmasList.get(position);

            String[] opciones = {"Editar hora", "Eliminar"};
            new AlertDialog.Builder(SetAlarmaActivity.this)
                    .setTitle("Selecciona una opción")
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            mostrarSelectorHoraParaEditar(alarma);
                        } else {
                            eliminarAlarma(alarma.getId());
                        }
                    }).show();
        });
    }

    private void cargarMedicinas() {
        api.obtenerMisMedicinas().enqueue(new Callback<List<ResponseMedicinaDto>>() {
            @Override
            public void onResponse(Call<List<ResponseMedicinaDto>> call, Response<List<ResponseMedicinaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaMedicinas = response.body();
                    List<String> nombres = new ArrayList<>();
                    for (ResponseMedicinaDto med : listaMedicinas) nombres.add(med.getNombre());

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            SetAlarmaActivity.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            nombres
                    );
                    spMedicinas.setAdapter(adapter);
                } else {
                    Toast.makeText(SetAlarmaActivity.this, "Error al cargar medicinas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ResponseMedicinaDto>> call, Throwable t) {
                Toast.makeText(SetAlarmaActivity.this, "Fallo conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarAlarmas() {
        api.verMisAlarmas().enqueue(new Callback<List<AlarmaResponseDto>>() {
            @Override
            public void onResponse(Call<List<AlarmaResponseDto>> call, Response<List<AlarmaResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    alarmasList = response.body();

                    List<String> datos = new ArrayList<>();
                    for (AlarmaResponseDto a : alarmasList) {
                        datos.add(a.getMedicinaNombre() + " - " + a.getHora());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            SetAlarmaActivity.this,
                            android.R.layout.simple_list_item_1,
                            datos
                    );
                    listAlarmas.setAdapter(adapter);
                } else {
                    Toast.makeText(SetAlarmaActivity.this, "Error al cargar alarmas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<AlarmaResponseDto>> call, Throwable t) {
                Toast.makeText(SetAlarmaActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarSelectorHora() {
        final Calendar ahora = Calendar.getInstance();
        int hora = ahora.get(Calendar.HOUR_OF_DAY);
        int minuto = ahora.get(Calendar.MINUTE);

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    horaSeleccionada = Calendar.getInstance();
                    horaSeleccionada.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    horaSeleccionada.set(Calendar.MINUTE, minute);
                    horaSeleccionada.set(Calendar.SECOND, 0);

                    tvHoraSeleccionada.setText(String.format("Hora seleccionada: %02d:%02d", hourOfDay, minute));
                },
                hora, minuto, true
        );
        timePicker.show();
    }

    private void programarAlarma() {
        if (listaMedicinas == null || listaMedicinas.isEmpty()) {
            Toast.makeText(this, "No tienes medicinas registradas", Toast.LENGTH_SHORT).show();
            return;
        }
        int index = spMedicinas.getSelectedItemPosition();
        ResponseMedicinaDto medicinaSeleccionada = listaMedicinas.get(index);

        if (horaSeleccionada == null) {
            Toast.makeText(this, "Selecciona una hora primero", Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar ahora = Calendar.getInstance();
        if (horaSeleccionada.before(ahora)) horaSeleccionada.add(Calendar.DAY_OF_MONTH, 1);

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("medicamento", medicinaSeleccionada.getNombre());
        intent.putExtra("medId", medicinaSeleccionada.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        //alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, horaSeleccionada.getTimeInMillis(), pendingIntent);

        Toast.makeText(this, "Alarma programada para " + medicinaSeleccionada.getNombre(), Toast.LENGTH_LONG).show();

        AlarmaRequestDto request = new AlarmaRequestDto();
        request.setPacienteId(pacienteId);
        request.setMedicinaId(medicinaSeleccionada.getId());
        request.setHora(String.format("%02d:%02d", horaSeleccionada.get(Calendar.HOUR_OF_DAY), horaSeleccionada.get(Calendar.MINUTE)));

        api.crearAlarma(request).enqueue(new Callback<AlarmaResponseDto>() {
            @Override
            public void onResponse(Call<AlarmaResponseDto> call, Response<AlarmaResponseDto> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(SetAlarmaActivity.this, "Alarma guardada en el servidor", Toast.LENGTH_SHORT).show();
                    cargarAlarmas();
                } else {
                    Toast.makeText(SetAlarmaActivity.this, "Error al guardar la alarma", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AlarmaResponseDto> call, Throwable t) {
                Toast.makeText(SetAlarmaActivity.this, "Fallo al conectar con el servidor: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarSelectorHoraParaEditar(AlarmaResponseDto alarma) {
        String[] parts = alarma.getHora().split(":");
        int hora = Integer.parseInt(parts[0]);
        int minuto = Integer.parseInt(parts[1]);

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute1) -> {
                    String nuevaHora = String.format("%02d:%02d", hourOfDay, minute1);
                    alarma.setHora(nuevaHora);

                    AlarmaRequestDto dto = new AlarmaRequestDto();
                    dto.setPacienteId(pacienteId);
                    dto.setMedicinaId(alarma.getMedicinaId());
                    dto.setHora(nuevaHora);

                    api.editarAlarma(alarma.getId(), dto).enqueue(new Callback<AlarmaResponseDto>() {
                        @Override
                        public void onResponse(Call<AlarmaResponseDto> call, Response<AlarmaResponseDto> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(SetAlarmaActivity.this, "Hora actualizada", Toast.LENGTH_SHORT).show();
                                cargarAlarmas();
                            }
                        }

                        @Override
                        public void onFailure(Call<AlarmaResponseDto> call, Throwable t) {
                            Toast.makeText(SetAlarmaActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                },
                hora, minuto, true
        );
        timePicker.show();
    }

    private void eliminarAlarma(Long alarmaId) {
        api.eliminarAlarma(alarmaId).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(SetAlarmaActivity.this, "Alarma eliminada", Toast.LENGTH_SHORT).show();
                    cargarAlarmas();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(SetAlarmaActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
