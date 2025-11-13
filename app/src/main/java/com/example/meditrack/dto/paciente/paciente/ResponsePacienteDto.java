package com.example.meditrack.dto.paciente.paciente;

public class ResponsePacienteDto {
    private Long id;
    private String name;
    private String phoneNumber;
    private String cuidadorName;

    public ResponsePacienteDto(Long id, String name, String phoneNumber, String cuidadorName) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.cuidadorName = cuidadorName;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getphoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCuidadorName() {
        return cuidadorName;
    }

    public void setCuidadorName(String cuidadorName) {
        this.cuidadorName = cuidadorName;
    }
}
