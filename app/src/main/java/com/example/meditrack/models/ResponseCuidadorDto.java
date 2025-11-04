package com.example.meditrack.models;

import java.util.List;

public class ResponseCuidadorDto {
    private Long id;
    private String name;
    private String email;
    private String relacionConPaciente;
    private List<String> pacientes;

    public ResponseCuidadorDto(Long id, String name, String email, String relacionConPaciente, List<String> pacientes) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.relacionConPaciente = relacionConPaciente;
        this.pacientes = pacientes;
    }


    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRelacionConPaciente() { return relacionConPaciente; }
    public List<String> getPacientes() { return pacientes; }
}
