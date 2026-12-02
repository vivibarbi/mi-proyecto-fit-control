
package com.example.fitcontrol.model;

import java.time.LocalDateTime;

public class EjercicioCatalogo {

    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String grupoMuscular;
    private String musculoPrincipal;
    private String musculosSecundarios;
    private String equipamiento;
    private String tipoEjercicio;
    private String nivelDificultad;
    private String instrucciones;
    private String urlImagen;
    private boolean esPersonalizado;
    private String propietario;
    private boolean activo;
    private LocalDateTime fechaCreacion;

    public EjercicioCatalogo() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getGrupoMuscular() { return grupoMuscular; }
    public void setGrupoMuscular(String grupoMuscular) { this.grupoMuscular = grupoMuscular; }

    public String getMusculoPrincipal() { return musculoPrincipal; }
    public void setMusculoPrincipal(String musculoPrincipal) { this.musculoPrincipal = musculoPrincipal; }

    public String getMusculosSecundarios() { return musculosSecundarios; }
    public void setMusculosSecundarios(String musculosSecundarios) { this.musculosSecundarios = musculosSecundarios; }

    public String getEquipamiento() { return equipamiento; }
    public void setEquipamiento(String equipamiento) { this.equipamiento = equipamiento; }

    public String getTipoEjercicio() { return tipoEjercicio; }
    public void setTipoEjercicio(String tipoEjercicio) { this.tipoEjercicio = tipoEjercicio; }

    public String getNivelDificultad() { return nivelDificultad; }
    public void setNivelDificultad(String nivelDificultad) { this.nivelDificultad = nivelDificultad; }

    public String getInstrucciones() { return instrucciones; }
    public void setInstrucciones(String instrucciones) { this.instrucciones = instrucciones; }

    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }

    public boolean isEsPersonalizado() { return esPersonalizado; }
    public void setEsPersonalizado(boolean esPersonalizado) { this.esPersonalizado = esPersonalizado; }

    public String getPropietario() { return propietario; }
    public void setPropietario(String propietario) { this.propietario = propietario; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
