package com.example.meditrack;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meditrack.adapters.ServicioAdapter;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.models.Servicio;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerServicios;
    private ServicioAdapter adapter;
    private List<Servicio> listaServicios;
    private TextView tvBienvenida;
    private MedicineApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Inicializar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarHome);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // Obtener nombre del Intent y mostrarlo
        String nombre = getIntent().getStringExtra("nombreUsuario");
        String firstName = (nombre != null && !nombre.isEmpty()) ? nombre.split(" ")[0] : "Usuario";
        tvBienvenida = findViewById(R.id.tvBienvenido);
        tvBienvenida.setText("Bienvenido, " + firstName);


        // Inicializar RecyclerView
        recyclerServicios = findViewById(R.id.recyclerServicios);
        recyclerServicios.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // Preparar lista de servicios
        listaServicios = new ArrayList<>();
        listaServicios.add(new Servicio("Medicamentos", R.drawable.medicamento, Color.parseColor("#FFC107")));
        listaServicios.add(new Servicio("Horarios", R.drawable.tomarmedicamentos, Color.parseColor("#4CAF50")));

        listaServicios.add(new Servicio("Emergencia", R.drawable.emergencia, Color.parseColor("#F44336")));
        listaServicios.add(new Servicio("Monitoreo", R.drawable.corazon, Color.parseColor("#FF9800")));

        adapter = new ServicioAdapter(this, listaServicios, servicio -> {
            switch (servicio.getNombre()) {
                case "Medicamentos":
                    startActivity(new Intent(HomeActivity.this, MisMedicinasActivity.class));
                    break;
                case "Horarios":
                    startActivity(new Intent(HomeActivity.this, SetAlarmaActivity.class));
                    break;
//                case "Monitoreo":
//                    startActivity(new Intent(HomeActivity.this, MonitoreoActivity.class));
//                    break;
//                case "Doctores":
//                    startActivity(new Intent(HomeActivity.this, DoctoresActivity.class));
//                    break;
            }
        });

        recyclerServicios.setAdapter(adapter);

        // Inicializar API
        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        TokenManager tokenManager = new TokenManager(this);
        String accessToken = tokenManager.getAccessToken();

        if (accessToken != null) {
            cargarDatosUsuario("Bearer " + accessToken);
        }

    }

    private void cargarDatosUsuario(String token) {
        api.obtenerMisDatos(token).enqueue(new Callback<ResponsePacienteDto>() {
            @Override
            public void onResponse(Call<ResponsePacienteDto> call, Response<ResponsePacienteDto> response) {
                ResponsePacienteDto paciente = response.body();
                String nombre = paciente.getName();
                String cuidador = paciente.getCuidadorName();
                String rol = "Paciente"; // o según backend

// Mostrar nombre
                String firstName = (nombre != null && !nombre.isEmpty()) ? nombre.split(" ")[0] : "Usuario";
                tvBienvenida.setText("Bienvenido, " + firstName);


// Mostrar cuidador (si existe)
                TextView tvCuidador = findViewById(R.id.tvCuidador);
                if (cuidador != null && !cuidador.isEmpty()) {
                    tvCuidador.setText("Cuidador: " + cuidador);
                } else {
                    tvCuidador.setText("Sin cuidador vinculado");
                }

            }

            @Override
            public void onFailure(Call<ResponsePacienteDto> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();
        TokenManager tokenManager = new TokenManager(this);
        String accessToken = tokenManager.getAccessToken();

        if (id == R.id.action_logout) {
            tokenManager.clear();
            startActivity(new Intent(this, LoginActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
            return true;

        } else if (id == R.id.action_vincular_cuidador) {
            mostrarDialogoVincularCuidador(accessToken);
            return true;
        }else if (id == R.id.action_update_paciente) {
            startActivity(new Intent(this, PerfilPacienteActivity.class));
            return true;
        }


        return super.onOptionsItemSelected(item);
    }

    private void mostrarDialogoVincularCuidador(String token) {
        final TextInputEditText input = new TextInputEditText(this);
        input.setHint("Ingresa código de cuidador");

        new MaterialAlertDialogBuilder(this)
                .setTitle("Vincular Cuidador")
                .setView(input)
                .setPositiveButton("Vincular", (dialog, which) -> {
                    String codigo = input.getText().toString().trim();
                    if (!codigo.isEmpty()) {
                        vincularCuidador(codigo, token);
                    } else {
                        Toast.makeText(this, "Ingresa un código válido", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void vincularCuidador(String codigo, String token) {
        api.vincularCuidador(codigo, "Bearer " + token).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String mensaje = response.body().get("mensaje");
                    Toast.makeText(HomeActivity.this, mensaje, Toast.LENGTH_SHORT).show();

                    cargarDatosUsuario(token);

                } else {
                    Toast.makeText(HomeActivity.this, "Error al vincular: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }




}
