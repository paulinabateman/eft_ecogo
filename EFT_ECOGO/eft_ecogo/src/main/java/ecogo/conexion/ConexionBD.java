package ecogo.conexion;


import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String SERVICIO = "oraclepoo_low";
    private static final String URL = "jdbc:oracle:thin:@" + SERVICIO;
    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "EcoGO2026_EFT";
    private static final String CARPETA_WALLET = "Wallet_OraclePOO";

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
                System.err.println("No fue posible cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
