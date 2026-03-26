package model;

import com.google.gson.Gson;

public class EstadoJuego {
    private String[][] tablero;
    private String jugadorActual;
    private String jugador1;
    private String jugador2;
    private String simboloJugador1;
    private String simboloJugador2;
    private int puntajeJugador1;
    private int puntajeJugador2;
    private int movimientos;
    private boolean juegoTerminado;
    private String tipoJuego;
    private boolean jugador1EligioX;

    public EstadoJuego() {
        this.tablero = new String[3][3];
        this.movimientos = 0;
        this.juegoTerminado = false;
        // Inicializar tablero vacío
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tablero[i][j] = "";
            }
        }
    }

    // Constructor completo
    public EstadoJuego(String jugador1, String jugador2, boolean jugador1EligioX, String tipoJuego) {
        this();
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.jugador1EligioX = jugador1EligioX;
        this.simboloJugador1 = jugador1EligioX ? "X" : "O";
        this.simboloJugador2 = jugador1EligioX ? "O" : "X";
        this.jugadorActual = simboloJugador1;
        this.tipoJuego = tipoJuego;
        this.puntajeJugador1 = 0;
        this.puntajeJugador2 = 0;
    }

    // Getters y Setters
    public String[][] getTablero() {
        return tablero;
    }

    public void setTablero(String[][] tablero) {
        this.tablero = tablero;
    }

    public String getJugadorActual() {
        return jugadorActual;
    }

    public void setJugadorActual(String jugadorActual) {
        this.jugadorActual = jugadorActual;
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

    public String getSimboloJugador1() {
        return simboloJugador1;
    }

    public void setSimboloJugador1(String simboloJugador1) {
        this.simboloJugador1 = simboloJugador1;
    }

    public String getSimboloJugador2() {
        return simboloJugador2;
    }

    public void setSimboloJugador2(String simboloJugador2) {
        this.simboloJugador2 = simboloJugador2;
    }

    public int getPuntajeJugador1() {
        return puntajeJugador1;
    }

    public void setPuntajeJugador1(int puntajeJugador1) {
        this.puntajeJugador1 = puntajeJugador1;
    }

    public int getPuntajeJugador2() {
        return puntajeJugador2;
    }

    public void setPuntajeJugador2(int puntajeJugador2) {
        this.puntajeJugador2 = puntajeJugador2;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public void setMovimientos(int movimientos) {
        this.movimientos = movimientos;
    }

    public boolean isJuegoTerminado() {
        return juegoTerminado;
    }

    public void setJuegoTerminado(boolean juegoTerminado) {
        this.juegoTerminado = juegoTerminado;
    }

    public String getTipoJuego() {
        return tipoJuego;
    }

    public void setTipoJuego(String tipoJuego) {
        this.tipoJuego = tipoJuego;
    }

    public boolean isJugador1EligioX() {
        return jugador1EligioX;
    }

    public void setJugador1EligioX(boolean jugador1EligioX) {
        this.jugador1EligioX = jugador1EligioX;
    }

    // Métodos de utilidad
    public void realizarMovimiento(int fila, int columna, String simbolo) {
        if (fila >= 0 && fila < 3 && columna >= 0 && columna < 3 && tablero[fila][columna].isEmpty()) {
            tablero[fila][columna] = simbolo;
            movimientos++;
        }
    }

    public boolean esCasillaVacia(int fila, int columna) {
        return fila >= 0 && fila < 3 && columna >= 0 && columna < 3 &&
                (tablero[fila][columna] == null || tablero[fila][columna].isEmpty());
    }

    public void cambiarTurno() {
        jugadorActual = jugadorActual.equals(simboloJugador1) ? simboloJugador2 : simboloJugador1;
    }

    public void reiniciarTablero() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tablero[i][j] = "";
            }
        }
        movimientos = 0;
        juegoTerminado = false;
        jugadorActual = simboloJugador1;
    }

    public String verificarGanador() {
        // Verificar filas
        for (int fila = 0; fila < 3; fila++) {
            if (!tablero[fila][0].isEmpty() &&
                    tablero[fila][0].equals(tablero[fila][1]) &&
                    tablero[fila][1].equals(tablero[fila][2])) {
                return tablero[fila][0];
            }
        }

        // Verificar columnas
        for (int col = 0; col < 3; col++) {
            if (!tablero[0][col].isEmpty() &&
                    tablero[0][col].equals(tablero[1][col]) &&
                    tablero[1][col].equals(tablero[2][col])) {
                return tablero[0][col];
            }
        }

        // Verificar diagonales
        if (!tablero[0][0].isEmpty() &&
                tablero[0][0].equals(tablero[1][1]) &&
                tablero[1][1].equals(tablero[2][2])) {
            return tablero[0][0];
        }

        if (!tablero[0][2].isEmpty() &&
                tablero[0][2].equals(tablero[1][1]) &&
                tablero[1][1].equals(tablero[2][0])) {
            return tablero[0][2];
        }

        return ""; // No hay ganador
    }

    public boolean esEmpate() {
        return movimientos >= 9 && verificarGanador().isEmpty();
    }

    public String getNombreJugadorActual() {
        return jugadorActual.equals(simboloJugador1) ? jugador1 : jugador2;
    }

    public String getNombreJugadorPorSimbolo(String simbolo) {
        return simbolo.equals(simboloJugador1) ? jugador1 : jugador2;
    }

    // Métodos para serialización JSON
    public String toJson() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }

    public static EstadoJuego fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, EstadoJuego.class);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("EstadoJuego{\n");
        sb.append("  Jugador1: ").append(jugador1).append(" (").append(simboloJugador1).append(")\n");
        sb.append("  Jugador2: ").append(jugador2).append(" (").append(simboloJugador2).append(")\n");
        sb.append("  Turno actual: ").append(getNombreJugadorActual()).append("\n");
        sb.append("  Puntajes: ").append(puntajeJugador1).append("-").append(puntajeJugador2).append("\n");
        sb.append("  Movimientos: ").append(movimientos).append("\n");
        sb.append("  Tablero:\n");

        for (int i = 0; i < 3; i++) {
            sb.append("  ");
            for (int j = 0; j < 3; j++) {
                String casilla = tablero[i][j].isEmpty() ? " " : tablero[i][j];
                sb.append("[").append(casilla).append("]");
            }
            sb.append("\n");
        }

        sb.append("}");
        return sb.toString();
    }
}