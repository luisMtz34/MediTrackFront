package com.example.meditrack.network;

import com.example.meditrack.models.RequestCuidadorDto;
import com.example.meditrack.models.RequestMedicinaDto;
import com.example.meditrack.models.RequestPacienteDto;
import com.example.meditrack.models.ResponseCuidadorDto;
import com.example.meditrack.models.ResponseMedicinaDto;
import com.example.meditrack.models.ResponsePacienteDto;
import com.example.meditrack.models.UserLoginRequest;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MedicineApi {

    @POST("medicinas/registrar")
    Call<ResponseMedicinaDto> registrarMedicina(@Body RequestMedicinaDto request);
    @POST("pacientes/registro")
    Call<ResponsePacienteDto> registrarPaciente(@Body RequestPacienteDto request);

    @POST("auth/acceder")
    Call<Map<String, String>> login(@Body UserLoginRequest request);

    @POST("auth/refresh")
    Call<Map<String, String>> refreshToken(@Body Map<String, String> request);

    @GET("pacientes/misdatos")
    Call<ResponsePacienteDto> obtenerMisDatos();

    @GET("medicinas/mias")
    Call<List<ResponseMedicinaDto>> obtenerMisMedicinas();

    @POST("cuidadores/registro")
    Call<ResponseCuidadorDto> registrarCuidador(@Body RequestCuidadorDto request);

    @GET("/cuidadores/pacientes-del-cuidador")
    Call<List<ResponsePacienteDto>> obtenerPacientesDelCuidador(
            @Header("Authorization") String token
    );

    @POST("pacientes/vincular")
    Call<String> vincularCuidador(
            @Query("codigo") String codigo,
            @Header("Authorization") String token
    );



}
