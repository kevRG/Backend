package com.example.springb.models;

import java.time.LocalDateTime;

/**
 * Números de la portada pública (index.html), que se ve sin iniciar sesión. Solo lleva totales:
 * ningún dato personal. reservaSegura es el porcentaje de depósitos con al menos 20 % de nivel
 * (null si no hay depósitos) y ultimaLectura es la lectura de sensor más reciente.
 */
public class ResumenPublico {
    private double litrosHoy;
    private double litrosAyer;
    private double promedioSemana;
    private Integer reservaSegura;
    private int sensoresEnLinea;
    private int cuadrillas;
    private LocalDateTime ultimaLectura;

    public ResumenPublico() {}

    public ResumenPublico(double litrosHoy, double litrosAyer, double promedioSemana, Integer reservaSegura,
                          int sensoresEnLinea, int cuadrillas, LocalDateTime ultimaLectura) {
        this.litrosHoy = litrosHoy;
        this.litrosAyer = litrosAyer;
        this.promedioSemana = promedioSemana;
        this.reservaSegura = reservaSegura;
        this.sensoresEnLinea = sensoresEnLinea;
        this.cuadrillas = cuadrillas;
        this.ultimaLectura = ultimaLectura;
    }

    public double getLitrosHoy() { return litrosHoy; }
    public void setLitrosHoy(double litrosHoy) { this.litrosHoy = litrosHoy; }

    public double getLitrosAyer() { return litrosAyer; }
    public void setLitrosAyer(double litrosAyer) { this.litrosAyer = litrosAyer; }

    public double getPromedioSemana() { return promedioSemana; }
    public void setPromedioSemana(double promedioSemana) { this.promedioSemana = promedioSemana; }

    public Integer getReservaSegura() { return reservaSegura; }
    public void setReservaSegura(Integer reservaSegura) { this.reservaSegura = reservaSegura; }

    public int getSensoresEnLinea() { return sensoresEnLinea; }
    public void setSensoresEnLinea(int sensoresEnLinea) { this.sensoresEnLinea = sensoresEnLinea; }

    public int getCuadrillas() { return cuadrillas; }
    public void setCuadrillas(int cuadrillas) { this.cuadrillas = cuadrillas; }

    public LocalDateTime getUltimaLectura() { return ultimaLectura; }
    public void setUltimaLectura(LocalDateTime ultimaLectura) { this.ultimaLectura = ultimaLectura; }
}
