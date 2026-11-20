package com.example.fitcontrol.model;

import java.time.LocalDate;

public class RegistroPeso {

    private Long id;

    private double peso;

    private LocalDate fecha;

    /*private Usuario usuario;*/
    private Long usuarioId;

    public RegistroPeso() {
    }

    public RegistroPeso(double peso, Long usuarioId, LocalDate fecha) {
        this.peso = peso;
        this.fecha = fecha;
        this.usuarioId = usuarioId;
    }

    public Long getId() {
        return id;
    }

    public double getPeso() {
        return peso;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setId(Long id) {
        this.id = id;
    }    

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }
}