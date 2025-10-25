package org.example.util;




import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/parqueadero_uniajc?serverTimezone=UTC";
    private static final String USUARIO = "'root@localhost'";
    private static final String CLAVE = "valencia";

    public static Connection getConnection() {
        try {
            // El driver es cargado automáticamente por JDBC 4.0+, pero esta es una buena práctica
            // Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            System.err.println("Error de conexión a la base de datos: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}