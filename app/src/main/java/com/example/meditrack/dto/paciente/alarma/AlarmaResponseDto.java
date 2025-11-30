package com.example.meditrack.dto.paciente.alarma;

public class AlarmaResponseDto {
    private Long id;
    private Long pacienteId;
    private Long medicinaId;
    private String medicinaNombre;
    private String hora;

    public AlarmaResponseDto() {}


    public String getMedicinaNombre() {
        return medicinaNombre;
    }

    public void setMedicinaNombre(String medicinaNombre) {
        this.medicinaNombre = medicinaNombre;
    }

    public Long getId() { return id; }
    public Long getPacienteId() { return pacienteId; }
    public Long getMedicinaId() { return medicinaId; }
    public String getHora() { return hora; }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public void setMedicinaId(Long medicinaId) {
        this.medicinaId = medicinaId;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }
}
