package com.example.meditrack.dto.paciente.medicina;

import java.util.Date;

public class ResponseMedicinaDto {
    private Long id;
    private String nombre;
    private String dosageForm;
    private Date expirationDate;
    private Long pacienteId;

    public ResponseMedicinaDto() {}

    public ResponseMedicinaDto(Long id, String nombre, String dosageForm, Date expirationDate, Long pacienteId) {
        this.id = id;
        this.nombre = nombre;
        this.dosageForm = dosageForm;
        this.expirationDate = expirationDate;
        this.pacienteId = pacienteId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setName(String nombre) {
        this.nombre = nombre;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public void setDosageForm(String dosageForm) {
        this.dosageForm = dosageForm;
    }

    public Date getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(Date expirationDate) {
        this.expirationDate = expirationDate;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }
}
