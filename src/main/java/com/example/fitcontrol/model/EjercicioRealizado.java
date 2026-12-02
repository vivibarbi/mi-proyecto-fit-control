package com.example.fitcontrol.model;

public class EjercicioRealizado {

    private Long ejercicioId;
    private String nombreEjercicio;
    private int seriesRealizadas;
    private int repeticionesRealizadas;
    private double pesoUtilizado;
    private boolean completado;

    public EjercicioRealizado() {
    }

    public Long getEjercicioId() { return ejercicioId; }
    public void setEjercicioId(Long ejercicioId) { this.ejercicioId = ejercicioId; }

    public String getNombreEjercicio() { return nombreEjercicio; }
    public void setNombreEjercicio(String nombreEjercicio) { this.nombreEjercicio = nombreEjercicio; }

    public int getSeriesRealizadas() { return seriesRealizadas; }
    public void setSeriesRealizadas(int seriesRealizadas) { this.seriesRealizadas = seriesRealizadas; }

    public int getRepeticionesRealizadas() { return repeticionesRealizadas; }
    public void setRepeticionesRealizadas(int repeticionesRealizadas) { this.repeticionesRealizadas = repeticionesRealizadas; }

    public double getPesoUtilizado() { return pesoUtilizado; }
    public void setPesoUtilizado(double pesoUtilizado) { this.pesoUtilizado = pesoUtilizado; }

    public boolean isCompletado() { return completado; }
    public void setCompletado(boolean completado) { this.completado = completado; }
}
