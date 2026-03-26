package model;

import enums.TipoJugador;

public class ConfiguracionJuego {
    private final String      nombreJugador1;
    private final String      nombreJugador2;
    private final boolean     jugador1EligioX;
    private final TipoJugador tipoJuego;

    public ConfiguracionJuego(String nombreJugador1, String nombreJugador2,
                              boolean jugador1EligioX, TipoJugador tipoJuego) {
        this.nombreJugador1  = nombreJugador1;
        this.nombreJugador2  = nombreJugador2;
        this.jugador1EligioX = jugador1EligioX;
        this.tipoJuego       = tipoJuego;
    }

    // Constructor para juego contra computadora
    public ConfiguracionJuego(String nombreJugador1, boolean jugador1EligioX) {
        this(nombreJugador1, "Computadora", jugador1EligioX, TipoJugador.JUGADOR_VS_COMPUTADORA);
    }

    // Getters
    public String getNombreJugador1() { return nombreJugador1; }
    public String getNombreJugador2() { return nombreJugador2; }
    public boolean isJugador1EligioX() { return jugador1EligioX; }
    public TipoJugador getTipoJuego() { return tipoJuego; }

    // Métodos de utilidad
    public String getSimboloJugador1() {
        return jugador1EligioX ? "X" : "O";
    }

    public String getSimboloJugador2() {
        return jugador1EligioX ? "O" : "X";
    }

    public boolean esJuegoContraComputadora() {
        return tipoJuego == TipoJugador.JUGADOR_VS_COMPUTADORA;
    }
}
