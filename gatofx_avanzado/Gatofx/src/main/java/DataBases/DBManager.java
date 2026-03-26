package DataBases;

import model.Partida;

import java.net.PortUnreachableException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DBManager {
    //creamos las tablas
    private static final String CREAR_TABLA_PARTIDAS = """
            CREATE TABLE IF NOT EXISTS PARTIDAS (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            fecha TEXT NOT NULL,
            hora TEXT NOT NULL,
            jugador1 TEXT NOT NULL,
            jugador2 TEXT NOT NULL,
            ganador TEXT NOT NULL,
            empate INTEGER DEFAULT 0,
            tipo_juego TEXT NOT NULL,
            estado TEXT DEFAULT 'COMPLETADA'
            )
            """;
    private static final String CREAR_TABLA_ESTADISTICAS = """
            CREATE TABLE IF NOT EXISTS ESTADISTICAS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                jugador TEXT NOT NULL UNIQUE,
                partidas_jugadas INTEGER DEFAULT 0,
                partidas_ganadas INTEGER DEFAULT 0,
                partidas_perdidas INTEGER DEFAULT 0,
                empates INTEGER DEFAULT 0
            )
            """;

    public static void inicializarDB (){
        try (Connection conn = ConexionSQLite.getconnection()){
            if (conn != null){
                Statement statement = conn.createStatement();
                statement.execute(CREAR_TABLA_PARTIDAS);
                statement.execute(CREAR_TABLA_ESTADISTICAS);
                System.out.println("Base de deatos inicializada");
            }
        } catch (SQLException e) {
            System.err.println("Error al inicializar la DB: "+ e.getMessage());
        }
    }
    public static boolean guardarPartida(String jugador1, String jugador2, String ganador,boolean esEmpate,String tipoJuego){
        String sql = """
                INSERT INTO PARTIDAS (fecha,hora,jugador1,jugador2,ganador,empate,tipo_juego)
                VALUES (?,?,?,?,?,?,?)
                """;
        try (Connection conn = ConexionSQLite.getconnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
            pstmt.setString(2, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            pstmt.setString(3, jugador1);
            pstmt.setString(4, jugador2);
            pstmt.setString(5, esEmpate ? "EMPATE" : ganador);
            pstmt.setInt(6, esEmpate ? 1 : 0);
            pstmt.setString(7, tipoJuego);

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                actualizarEstadisticas(jugador1, jugador2, ganador, esEmpate);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("error al guardar partida: "+e.getMessage());
        }
        return false;
    }

    private static void actualizarEstadisticas(String jugador1, String jugador2, String ganador, boolean esEmpate) {
        actualizarEstadisticasJugador(jugador1, ganador.equals(jugador1), esEmpate);
        if (!jugador2.equals("Computadora")){
            actualizarEstadisticasJugador(jugador2,ganador.equals(jugador2),esEmpate);
        }
    }

    private static void actualizarEstadisticasJugador(String jugador, boolean gano, boolean empate) {
        String sqlSelect = "SELECT * FROM ESTADISTICAS WHERE jugador = ?";
        String sqlInsert = """
                INSERT INTO ESTADISTICAS (jugador, partidas_jugadas, partidas_ganadas, partidas_perdidas, empates)
                VALUES (?,1,?,?,?)
                """;
        String sqlUpdate = """
                UPDATE ESTADISTICAS SET 
                partidas_jugadas = partidas_jugadas + 1,
                partidas_ganadas = partidas_ganadas + ?,
                partidas_perdidas = partidas_perdidas + ?,
                empates = empates + ?
                WHERE jugador = ?
                """;
        try (Connection conn = ConexionSQLite.getconnection()){
            try(PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setString(1,jugador);
                ResultSet rs = selectStmt.executeQuery();
                if (rs.next()){
                    try (PreparedStatement updateStmt = conn.prepareStatement(sqlUpdate)) {
                        updateStmt.setInt(1, gano ? 1 : 0);
                        updateStmt.setInt(2, (!gano && !empate) ? 1 : 0);
                        updateStmt.setInt(3, empate ? 1 : 0);
                        updateStmt.setString(4, jugador);
                        updateStmt.executeUpdate();
                    }
                }else {
                    try (PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {
                        insertStmt.setString(1, jugador);
                        insertStmt.setInt(2, gano ? 1 : 0);
                        insertStmt.setInt(3, (!gano && !empate) ? 1 : 0);
                        insertStmt.setInt(4, empate ? 1 : 0);
                        insertStmt.executeUpdate();
                    }
                }

            }
        }catch (SQLException e){
            System.err.println("Error al actualizar estadisticas "+e.getMessage());
        }

    }
    //aqui se obtienen partidas
    public static List<Partida> obtenerTodasLasPartidas(){
        List<Partida> partidas = new ArrayList<>();
        String sql = "SELECT * FROM PARTIDAS ORDER BY fecha DESC, hora DESC";

        try (Connection conn = ConexionSQLite.getconnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Partida partida = new Partida(
                        rs.getInt("id"),
                        rs.getString("fecha"),
                        rs.getString("hora"),
                        rs.getString("jugador1"),
                        rs.getString("jugador2"),
                        rs.getString("ganador"),
                        rs.getInt("empate") == 1,
                        rs.getString("tipo_juego"),
                        rs.getString("estado")
                );
                partidas.add(partida);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener partidas: " + e.getMessage());
        }

        return partidas;
    }
    public static List<Partida> obtenerPartidasPorJugador(String nombreJugador) {
        List<Partida> partidas = new ArrayList<>();
        String sql = """
                SELECT * FROM PARTIDAS 
                WHERE jugador1 = ? OR jugador2 = ? 
                ORDER BY fecha DESC, hora DESC
                """;

        try (Connection conn = ConexionSQLite.getconnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombreJugador);
            pstmt.setString(2, nombreJugador);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Partida partida = new Partida(
                            rs.getInt("id"),
                            rs.getString("fecha"),
                            rs.getString("hora"),
                            rs.getString("jugador1"),
                            rs.getString("jugador2"),
                            rs.getString("ganador"),
                            rs.getInt("empate") == 1,
                            rs.getString("tipo_juego"),
                            rs.getString("estado")
                    );
                    partidas.add(partida);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener partidas por jugador: " + e.getMessage());
        }

        return partidas;
    }

    // Cargar una partida específica
    public static Partida cargarPartida(int idPartida) {
        String sql = "SELECT * FROM PARTIDAS WHERE id = ?";

        try (Connection conn = ConexionSQLite.getconnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPartida);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Partida(
                            rs.getInt("id"),
                            rs.getString("fecha"),
                            rs.getString("hora"),
                            rs.getString("jugador1"),
                            rs.getString("jugador2"),
                            rs.getString("ganador"),
                            rs.getInt("empate") == 1,
                            rs.getString("tipo_juego"),
                            rs.getString("estado")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al cargar partida: " + e.getMessage());
        }

        return null;
    }

    // Obtener estadísticas de un jugador
    public static String[] obtenerEstadisticasJugador(String nombreJugador) {
        String sql = "SELECT * FROM ESTADISTICAS WHERE jugador = ?";

        try (Connection conn = ConexionSQLite.getconnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombreJugador);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                            String.valueOf(rs.getInt("partidas_jugadas")),
                            String.valueOf(rs.getInt("partidas_ganadas")),
                            String.valueOf(rs.getInt("partidas_perdidas")),
                            String.valueOf(rs.getInt("empates"))
                    };
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener estadísticas: " + e.getMessage());
        }

        return new String[]{"0", "0", "0", "0"};
    }

    // Eliminar una partida
    public static boolean eliminarPartida(int idPartida) {
        String sql = "DELETE FROM PARTIDAS WHERE id = ?";

        try (Connection conn = ConexionSQLite.getconnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPartida);
            int filasAfectadas = pstmt.executeUpdate();

            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar partida: " + e.getMessage());
        }

        return false;
    }
}
