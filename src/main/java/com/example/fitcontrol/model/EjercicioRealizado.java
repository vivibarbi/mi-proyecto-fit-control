package com.example.fitcontrol.model;

import java.util.ArrayList;
import java.util.List;

public class EjercicioRealizado {

    private Long ejercicioId;
    private String nombreEjercicio;
    private int seriesRealizadas;
    private int repeticionesRealizadas;
    private double pesoUtilizado;
    private boolean completado;

    private List<SerieRealizada> series = new ArrayList<>();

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

    public List<SerieRealizada> getSeries() { return series; }
    public void setSeries(List<SerieRealizada> series) {
        this.series = series != null ? series : new ArrayList<>();
    }
}
