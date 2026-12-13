package ecogo.conexion;


import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String SERVICIO = "";
    private static final String URL = "" + SERVICIO;
    private static final String USUARIO = "";
    private static final String CLAVE = "";

    private static final String CARPETA_WALLET = "";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        System.setProperty("oracle.net.tns_admin", Paths.get(CARPETA_WALLET).toAbsolutePath().toString());
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
