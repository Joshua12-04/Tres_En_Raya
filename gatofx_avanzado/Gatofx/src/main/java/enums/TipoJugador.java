package enums;

public enum TipoJugador {
        JUGADOR_VS_JUGADOR("Jugador vs Jugador"),
        JUGADOR_VS_COMPUTADORA("Jugador vs Computadora");

        private final String descripcion;

        TipoJugador(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }

        @Override
        public String toString() {
            return descripcion;
        }
    }

