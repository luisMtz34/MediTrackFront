package com.example.meditrack.models;

import java.util.Date;

public class RequestMedicinaDto {
    private String nombre;
    private String dosageForm;
    private String expirationDate;
    private Long pacienteId;

    public RequestMedicinaDto() {}

    public RequestMedicinaDto(String nombre, String dosageForm, String  expirationDate, Long pacienteId) {
        this.nombre = nombre;
        this.dosageForm = dosageForm;
        this.expirationDate = expirationDate;
        this.pacienteId = pacienteId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public void setDosageForm(String dosageForm) {
        this.dosageForm = dosageForm;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }
}

