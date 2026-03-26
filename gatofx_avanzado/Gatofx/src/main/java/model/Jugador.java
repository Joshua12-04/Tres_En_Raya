package model;

import java.lang.classfile.instruction.ThrowInstruction;

public class Jugador {
    private String  nombre;
    private int     puntaje;
    private int     juegosGanados;
    private boolean esJugadorX;
    private boolean esComputadora;

    public Jugador(String nombre, int puntaje, int juegosGanados, boolean esJugadorX) {
        this.nombre        = nombre;
        this.puntaje       = puntaje;
        this.juegosGanados = juegosGanados;
        this.esJugadorX    = esJugadorX;
        this.esComputadora = false;
    }

    // Constructor para jugador computadora
    public Jugador(String nombre, boolean esJugadorX, boolean esComputadora) {
        this(nombre, 0, 0, esJugadorX);
        this.esComputadora = esComputadora;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getPuntaje() { return puntaje; }
    public void setPuntaje(int puntaje) { this.puntaje = puntaje; }

    public int getJuegosGanados() { return juegosGanados; }
    public void setJuegosGanados(int juegosGanados) { this.juegosGanados = juegosGanados; }

    public boolean isEsJugadorX() { return esJugadorX; }
    public void setEsJugadorX(boolean esJugadorX) { this.esJugadorX = esJugadorX; }

    public boolean isEsComputadora() { return esComputadora; }
    public void setEsComputadora(boolean esComputadora) { this.esComputadora = esComputadora; }

    // Métodos de utilidad
    public String getSimbolo() {
        return esJugadorX ? "X" : "O";
    }

    public void incrementarPuntaje() {
        this.puntaje++;
    }

    public void incrementarJuegosGanados() {
        this.juegosGanados++;
    }

    public void reiniciarPuntaje() {
        this.puntaje = 0;
    }

    @Override
    public String toString() {
        return String.format("Jugador{nombre='%s', puntaje=%d, símbolo='%s'}",
                nombre, puntaje, getSimbolo());
    }
}
