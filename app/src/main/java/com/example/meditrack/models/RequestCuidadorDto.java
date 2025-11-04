package com.example.meditrack.models;

public class RequestCuidadorDto {
    private String name;
    private String email;
    private String password;
    private String relacionConPaciente; // quedará nula por ahora

    public RequestCuidadorDto(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.relacionConPaciente = null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRelacionConPaciente() {
        return relacionConPaciente;
    }

    public void setRelacionConPaciente(String relacionConPaciente) {
        this.relacionConPaciente = relacionConPaciente;
    }
}
