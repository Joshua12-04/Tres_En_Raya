package DataBases;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class ConexionSQLite {
    private static final String URL = "jdbc:sqlite:partidas.db";

    public static Connection getconnection (){
        try {

            return DriverManager.getConnection(URL);

        } catch (SQLException e) {
            System.err.println("No se pudo conectar: "+ e.getMessage());
            return null;
        }

    }



    public static void CloseConnection (Connection conn){
        try {
            if (conn != null && !conn.isClosed()){
                conn.close();
                System.out.println("Conexion cerrada correctamente");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexionn: "+e.getMessage());
        }
    }

}
