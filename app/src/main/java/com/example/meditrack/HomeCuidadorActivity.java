package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.auth0.android.jwt.JWT;
import com.example.meditrack.adapters.PacienteAdapter;
import com.example.meditrack.dto.paciente.cuidador.ResponseCuidadorDto;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeCuidadorActivity extends AppCompatActivity {

    private RecyclerView recyclerPacientes;
    private PacienteAdapter adapter;
    private TextView tvBienvenidoCuidador, tvCodigoVinculacion;
    private FloatingActionButton btnAgregarPaciente;
    private MedicineApi api;

    String accessToken;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_cuidador);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarHomeCuidador);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // Vistas
        tvBienvenidoCuidador = findViewById(R.id.tvBienvenidoCuidador);
        tvCodigoVinculacion = findViewById(R.id.tvCodigoVinculacion);
        recyclerPacientes = findViewById(R.id.recyclerPacientes);
        btnAgregarPaciente = findViewById(R.id.btnAgregarPaciente);
        recyclerPacientes.setLayoutManager(new LinearLayoutManager(this));

        // API y token
        api = RetrofitCliente.getClient(this).create(MedicineApi.class);
        TokenManager tokenManager = new TokenManager(this);
        accessToken = tokenManager.getAccessToken();

        // Mostrar nombre desde el token
        if (accessToken != null) {
            JWT jwt = new JWT(accessToken);
            String name = jwt.getClaim("name").asString();
            if (name != null) {
                tvBienvenidoCuidador.setText("Bienvenido, " + name.split(" ")[0]);
            }

            cargarDatosCuidador(accessToken);

            cargarPacientes(accessToken);
        }

        // Botón agregar paciente
        btnAgregarPaciente.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterPatientByCuidadorActivity.class)));
    }

    private void cargarDatosCuidador(String token) {
        api.obtenerMisDatosCuidador("Bearer " + token).enqueue(new Callback<ResponseCuidadorDto>() {
            @Override
            public void onResponse(Call<ResponseCuidadorDto> call, Response<ResponseCuidadorDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String codigo = response.body().getCodigoVinculacion();
                    tvCodigoVinculacion.setText("Código de vinculación: " + codigo);
                } else {
                    tvCodigoVinculacion.setText("Código no disponible");
                    Toast.makeText(HomeCuidadorActivity.this, "No se pudo obtener el código", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseCuidadorDto> call, Throwable t) {
                tvCodigoVinculacion.setText("Error de conexión");
                Toast.makeText(HomeCuidadorActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarPacientes(String token) {
        api.obtenerPacientesDelCuidador("Bearer " + token).enqueue(new Callback<List<ResponsePacienteDto>>() {
            @Override
            public void onResponse(Call<List<ResponsePacienteDto>> call, Response<List<ResponsePacienteDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter = new PacienteAdapter(response.body(), paciente -> {
                        Intent intent = new Intent(HomeCuidadorActivity.this, EditPacienteActivity.class);
                        intent.putExtra("pacienteId", paciente.getId());
                        startActivity(intent);
                    });

                    recyclerPacientes.setAdapter(adapter);
                } else {
                    Toast.makeText(HomeCuidadorActivity.this, "No se pudieron cargar los pacientes", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ResponsePacienteDto>> call, Throwable t) {
                Toast.makeText(HomeCuidadorActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // Menú (cerrar sesión)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home_cuidador, menu);
        return true;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarPacientes(accessToken);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            TokenManager tokenManager = new TokenManager(this);
            tokenManager.clear();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
