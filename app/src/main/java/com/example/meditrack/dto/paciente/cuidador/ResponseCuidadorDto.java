package com.example.meditrack.dto.paciente.cuidador;

import java.util.List;

public class ResponseCuidadorDto {
    private Long id;
    private String name;
    private String phoneNumber;
    private String relacionConPaciente;
    private String codigoVinculacion;

    private List<String> pacientes;

    public ResponseCuidadorDto(Long id, String name, String phoneNumber, String relacionConPaciente, String codigoVinculacion, List<String> pacientes) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.relacionConPaciente = relacionConPaciente;
        this.codigoVinculacion = codigoVinculacion;
        this.pacientes = pacientes;
    }

    public String getCodigoVinculacion() {
        return codigoVinculacion;
    }

    public void setCodigoVinculacion(String codigoVinculacion) {
        this.codigoVinculacion = codigoVinculacion;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getphoneNumber() { return phoneNumber; }
    public String getRelacionConPaciente() { return relacionConPaciente; }
    public List<String> getPacientes() { return pacientes; }
}
