package com.example.meditrack.dto.paciente.alarma;

public class AlarmaRequestDto {
    private Long pacienteId;
    private Long medicinaId;
    private String hora;

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public Long getMedicinaId() {
        return medicinaId;
    }

    public void setMedicinaId(Long medicinaId) {
        this.medicinaId = medicinaId;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }
}
