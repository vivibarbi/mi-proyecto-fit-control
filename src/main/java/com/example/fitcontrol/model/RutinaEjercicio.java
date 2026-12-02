package com.example.fitcontrol.model;

public class RutinaEjercicio {

    private Long ejercicioId;
    private int series;
    private int repeticiones;
    private double peso;
    private int descanso;

    public RutinaEjercicio() {
    }

    public Long getEjercicioId() { return ejercicioId; }
    public void setEjercicioId(Long ejercicioId) { this.ejercicioId = ejercicioId; }

    public int getSeries() { return series; }
    public void setSeries(int series) { this.series = series; }

    public int getRepeticiones() { return repeticiones; }
    public void setRepeticiones(int repeticiones) { this.repeticiones = repeticiones; }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }

    public int getDescanso() { return descanso; }
    public void setDescanso(int descanso) { this.descanso = descanso; }
}
