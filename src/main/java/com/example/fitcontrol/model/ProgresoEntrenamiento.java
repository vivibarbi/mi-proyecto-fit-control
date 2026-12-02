package com.example.fitcontrol.model;

import java.time.LocalDate;

public class ProgresoEntrenamiento {

    private Long id;
    private String usuario;
    private LocalDate fecha;
    private String estado;
    private int cantidadEntrenamientos;
    private int cantidadEjercicios;
    private int cantidadSeries;
    private double volumenTotal;
    private int duracionMinutos;

    public ProgresoEntrenamiento() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getCantidadEntrenamientos() { return cantidadEntrenamientos; }
    public void setCantidadEntrenamientos(int cantidadEntrenamientos) { this.cantidadEntrenamientos = cantidadEntrenamientos; }

    public int getCantidadEjercicios() { return cantidadEjercicios; }
    public void setCantidadEjercicios(int cantidadEjercicios) { this.cantidadEjercicios = cantidadEjercicios; }

    public int getCantidadSeries() { return cantidadSeries; }
    public void setCantidadSeries(int cantidadSeries) { this.cantidadSeries = cantidadSeries; }

    public double getVolumenTotal() { return volumenTotal; }
    public void setVolumenTotal(double volumenTotal) { this.volumenTotal = volumenTotal; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }
}
