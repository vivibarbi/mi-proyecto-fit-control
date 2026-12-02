package com.example.fitcontrol.model;

import java.util.ArrayList;
import java.util.List;

public class Rutina {

    private Long id;
    private String nombre;
    private String descripcion;
    private String propietario;
    private List<String> dias = new ArrayList<>();
    private List<RutinaEjercicio> ejercicios = new ArrayList<>();
    private boolean activo;

    public Rutina() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getPropietario() { return propietario; }
    public void setPropietario(String propietario) { this.propietario = propietario; }

    public List<String> getDias() { return dias; }
    public void setDias(List<String> dias) { this.dias = dias; }

    public List<RutinaEjercicio> getEjercicios() { return ejercicios; }
    public void setEjercicios(List<RutinaEjercicio> ejercicios) { this.ejercicios = ejercicios; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
