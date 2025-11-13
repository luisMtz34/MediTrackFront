package com.example.meditrack.dto.paciente.paciente;

public class RequestPacienteDto {
    private String nombre;
    private String phoneNumber;
    private String password;

    public RequestPacienteDto(String nombre, String phoneNumber, String password) {
        this.nombre = nombre;
        this.phoneNumber = phoneNumber;
        this.password = password;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
