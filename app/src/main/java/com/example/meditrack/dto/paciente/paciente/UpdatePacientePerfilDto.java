package com.example.meditrack.dto.paciente.paciente;

import java.util.List;

public class UpdatePacientePerfilDto {
    private String nombre;
    private String password;
    private Integer edad;
    private String curp;
    private List<String> enfermedadesCronicas;

    public UpdatePacientePerfilDto() {
    }

    public UpdatePacientePerfilDto(String nombre, String password, Integer edad, String curp, List<String> enfermedadesCronicas) {
        this.nombre = nombre;
        this.password = password;
        this.edad = edad;
        this.curp = curp;
        this.enfermedadesCronicas = enfermedadesCronicas;
    }

    // Getters y setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getEdad() { return edad; }
    public void setEdad(Integer edad) { this.edad = edad; }

    public String getCurp() { return curp; }
    public void setCurp(String curp) { this.curp = curp; }

    public List<String> getEnfermedadesCronicas() { return enfermedadesCronicas; }
    public void setEnfermedadesCronicas(List<String> enfermedadesCronicas) {
        this.enfermedadesCronicas = enfermedadesCronicas;
    }
}
