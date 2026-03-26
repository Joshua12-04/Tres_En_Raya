package model;

import com.google.gson.Gson;

public class Partida {
    private int id;
    private String fecha;
    private String hora;
    private String jugador1;
    private String jugador2;
    private String ganador;
    private boolean empate;
    private String tipoJuego;
    private String estado;

    // Constructor completo
    public Partida(int id, String fecha, String hora, String jugador1, String jugador2,
                   String ganador, boolean empate, String tipoJuego, String estado) {
        this.id = id;
        this.fecha = fecha;
        this.hora = hora;
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.ganador = ganador;
        this.empate = empate;
        this.tipoJuego = tipoJuego;
        this.estado = estado;
    }

    // Constructor sin ID (para nuevas partidas)
    public Partida(String fecha, String hora, String jugador1, String jugador2,
                   String ganador, boolean empate, String tipoJuego) {
        this.fecha = fecha;
        this.hora = hora;
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.ganador = ganador;
        this.empate = empate;
        this.tipoJuego = tipoJuego;
        this.estado = "COMPLETADA";
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getJugador1() {
        return jugador1;
    }

    public void setJugador1(String jugador1) {
        this.jugador1 = jugador1;
    }

    public String getJugador2() {
        return jugador2;
    }

    public void setJugador2(String jugador2) {
        this.jugador2 = jugador2;
    }

    public String getGanador() {
        return ganador;
    }

    public void setGanador(String ganador) {
        this.ganador = ganador;
    }

    public boolean isEmpate() {
        return empate;
    }

    public void setEmpate(boolean empate) {
        this.empate = empate;
    }

    public String getTipoJuego() {
        return tipoJuego;
    }

    public void setTipoJuego(String tipoJuego) {
        this.tipoJuego = tipoJuego;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Método para convertir a JSON
    public String toJson() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }

    // Método para crear desde JSON
    public static Partida fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, Partida.class);
    }

    @Override
    public String toString() {
        return String.format("Partida{id=%d, fecha='%s', hora='%s', jugador1='%s', jugador2='%s', " +
                        "ganador='%s', empate=%s, tipoJuego='%s', estado='%s'}",
                id, fecha, hora, jugador1, jugador2, ganador, empate, tipoJuego, estado);
    }

    // Método para obtener el resultado de la partida
    public String getResultado() {
        if (empate) {
            return "EMPATE";
        }
        return "Ganó: " + ganador;
    }

    // Método para verificar si un jugador participó en esta partida
    public boolean participoJugador(String nombreJugador) {
        return jugador1.equals(nombreJugador) || jugador2.equals(nombreJugador);
    }

    //Método para obtener el oponente de un jugador
    public String getOponente(String nombreJugador) {
        if (jugador1.equals(nombreJugador)) {
            return jugador2;
        } else if (jugador2.equals(nombreJugador)) {
            return jugador1;
        }
        return null;
    }
}