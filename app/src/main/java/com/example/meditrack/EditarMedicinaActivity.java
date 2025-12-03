package com.example.meditrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.dto.paciente.medicina.RequestMedicinaDto;
import com.example.meditrack.dto.paciente.medicina.ResponseMedicinaDto;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditarMedicinaActivity extends AppCompatActivity {

    private Long id;
    private MedicineApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_medicina);

        EditText inputNombre = findViewById(R.id.inputNombre);
        EditText inputForma = findViewById(R.id.inputForma);
        EditText inputFecha = findViewById(R.id.inputFecha);
        Button btnGuardar = findViewById(R.id.btnGuardarCambios);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        id = getIntent().getLongExtra("id", -1);
        inputNombre.setText(getIntent().getStringExtra("nombre"));
        inputForma.setText(getIntent().getStringExtra("forma"));

        long fechaMillis = getIntent().getLongExtra("fecha", 0);
        Date fechaExp = new Date(fechaMillis);

        inputFecha.setText(new SimpleDateFormat("yyyy-MM-dd").format(fechaExp));

        btnGuardar.setOnClickListener(v -> {

            String nombre = inputNombre.getText().toString();
            String forma = inputForma.getText().toString();
            String fechaStr = inputFecha.getText().toString();

            Date fecha;
            try {
                fecha = new SimpleDateFormat("yyyy-MM-dd").parse(fechaStr);
            } catch (ParseException e) {
                Toast.makeText(this, "Formato de fecha inválido", Toast.LENGTH_SHORT).show();
                return;
            }

            String fechaFormateada = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(fecha);

            RequestMedicinaDto dto = new RequestMedicinaDto(
                    nombre,
                    forma,
                    fechaFormateada,
                    null
            );


            api.actualizarMedicina(id, dto).enqueue(new Callback<ResponseMedicinaDto>() {
                @Override
                public void onResponse(Call<ResponseMedicinaDto> call, Response<ResponseMedicinaDto> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(EditarMedicinaActivity.this, "Actualizado correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(EditarMedicinaActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseMedicinaDto> call, Throwable t) {
                    Toast.makeText(EditarMedicinaActivity.this, "Fallo: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        });
    }
}
