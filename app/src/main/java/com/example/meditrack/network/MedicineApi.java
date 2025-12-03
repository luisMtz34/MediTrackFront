package com.example.meditrack.network;

import com.example.meditrack.dto.paciente.alarma.AlarmaRequestDto;
import com.example.meditrack.dto.paciente.alarma.AlarmaResponseDto;
import com.example.meditrack.dto.paciente.cuidador.RequestCuidadorDto;
import com.example.meditrack.dto.paciente.medicina.RequestMedicinaDto;
import com.example.meditrack.dto.paciente.paciente.RequestPacienteDto;
import com.example.meditrack.dto.paciente.cuidador.ResponseCuidadorDto;
import com.example.meditrack.dto.paciente.medicina.ResponseMedicinaDto;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.dto.paciente.paciente.ResponsePacientePerfilDto;
import com.example.meditrack.dto.paciente.paciente.UpdatePacientePerfilDto;
import com.example.meditrack.models.UserLoginRequest;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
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
    Call<ResponsePacienteDto> obtenerMisDatos(
            @Header("Authorization") String token
    );


    @GET("medicinas/mias")
    Call<List<ResponseMedicinaDto>> obtenerMisMedicinas();

    @POST("cuidadores/registro")
    Call<ResponseCuidadorDto> registrarCuidador(@Body RequestCuidadorDto request);

    @GET("/cuidadores/pacientes-del-cuidador")
    Call<List<ResponsePacienteDto>> obtenerPacientesDelCuidador(
            @Header("Authorization") String token
    );

    @POST("pacientes/vincular-cuidador")
    Call<Map<String, String>> vincularCuidador(
            @Query("codigo") String codigo,
            @Header("Authorization") String token
    );

    @GET("cuidadores/mis-datos")
    Call<ResponseCuidadorDto> obtenerMisDatosCuidador(@Header("Authorization") String token);


    @POST("/alarmas/crear")
    Call<AlarmaResponseDto> crearAlarma(@Body AlarmaRequestDto request);

    @GET("alarmas/mias")
    Call<List<AlarmaResponseDto>> verMisAlarmas();

    @PUT("pacientes/{id}/perfil")
    Call<ResponsePacienteDto> actualizarPerfilPaciente(
            @Path("id") Long id,
            @Body UpdatePacientePerfilDto dto
    );

    @GET("pacientes/perfil")
    Call<ResponsePacientePerfilDto> obtenerPerfil();

    @POST("cuidadores/registrar-paciente")
    Call<ResponsePacienteDto> registrarPacienteDesdeCuidador(
            @Header("Authorization") String token,
            @Body RequestPacienteDto request
    );

    @GET("cuidadores/pacientes/{id}")
    Call<ResponsePacientePerfilDto> obtenerPacientePorId(
            @Header("Authorization") String token,
            @Path("id") Long pacienteId
    );

    @PUT("cuidadores/pacientes/{id}/perfil")
    Call<ResponsePacientePerfilDto> actualizarPerfilPaciente(
            @Header("Authorization") String token,
            @Path("id") Long pacienteId,
            @Body UpdatePacientePerfilDto updateDto
    );

    @DELETE("cuidadores/{id}/desvincular")
    Call<Void> desvincularPaciente(@Header("Authorization") String token, @Path("id") Long pacienteId);

    @DELETE("pacientes/desvincular-cuidador")
    Call<Map<String, String>> desvincularCuidador(@Header("Authorization") String token);

    @DELETE("/medicinas/{id}")
    Call<Void> eliminarMedicina(@Path("id") Long id);

    @PUT("/medicinas/{id}")
    Call<ResponseMedicinaDto> actualizarMedicina(@Path("id") Long id, @Body RequestMedicinaDto dto);

    @PUT("alarmas/{id}/editar")
    Call<AlarmaResponseDto> editarAlarma(@Path("id") Long alarmaId, @Body AlarmaRequestDto dto);

    @DELETE("alarmas/{id}/eliminar")
    Call<Map<String, String>> eliminarAlarma(@Path("id") Long alarmaId);

}
