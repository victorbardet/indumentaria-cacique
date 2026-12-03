package cl.duoc.cacique.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Crea conexiones JDBC. Valores de demostración (XAMPP): usuario root, clave vacía. */
public class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/cacique?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";

    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra la conexión sin propagar errores (se usa en bloques finally). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ignorado) {
                // nada más que hacer: la conexión ya no es utilizable
            }
        }
    }
}
