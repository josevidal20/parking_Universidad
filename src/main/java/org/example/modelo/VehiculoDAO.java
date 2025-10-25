package org.example.modelo;


import org.example.util.ConexionDB;
import java.sql.*;
import java.util.UUID;

public class VehiculoDAO {

    /**
     * Registra un nuevo cliente, su vehículo y genera un QR asociado,
     * todo dentro de una transacción para asegurar la integridad.
     * * @param cliente El objeto Cliente con los datos.
     * @param placa La placa del vehículo.
     * @param idTipoVehiculo El ID del tipo de vehículo (ej: 1=Moto, 2=Auto).
     * @return El código QR generado si la transacción es exitosa, null si falla.
     */
    public String registrarVehiculoYGenerarQR(Cliente cliente, String placa, int idTipoVehiculo) {
        Connection conn = null;
        String codigoQR = null;

        String sqlInsertCliente = "INSERT INTO CLIENTE (Nombre, Apellido, Correo, Telefono, ID_Tipo_Usuario) VALUES (?, ?, ?, ?, ?)";
        String sqlInsertVehiculo = "INSERT INTO VEHICULO (Placa, ID_Tipo_Vehiculo, ID_Usuario) VALUES (?, ?, ?)";
        String sqlInsertQR = "INSERT INTO QR (Codigo, Fecha_Creacion, ID_Vehiculo, ID_Estado_QR) VALUES (?, NOW(), ?, ?)";

        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false); // Iniciar Transacción

            int idUsuarioGenerado = 0;

            // 1. Insertar CLIENTE
            try (PreparedStatement stmtCliente = conn.prepareStatement(sqlInsertCliente, Statement.RETURN_GENERATED_KEYS)) {
                stmtCliente.setString(1, cliente.getNombre());
                stmtCliente.setString(2, cliente.getApellido());
                stmtCliente.setString(3, cliente.getCorreo());
                stmtCliente.setString(4, cliente.getTelefono());
                stmtCliente.setInt(5, cliente.getIdTipoUsuario());
                stmtCliente.executeUpdate();

                ResultSet rs = stmtCliente.getGeneratedKeys();
                if (rs.next()) {
                    idUsuarioGenerado = rs.getInt(1);
                } else {
                    throw new SQLException("Fallo al obtener el ID del Cliente generado.");
                }
            }

            int idVehiculoGenerado = 0;

            // 2. Insertar VEHICULO
            try (PreparedStatement stmtVehiculo = conn.prepareStatement(sqlInsertVehiculo, Statement.RETURN_GENERATED_KEYS)) {
                stmtVehiculo.setString(1, placa);
                stmtVehiculo.setInt(2, idTipoVehiculo);
                stmtVehiculo.setInt(3, idUsuarioGenerado);
                stmtVehiculo.executeUpdate();

                ResultSet rs = stmtVehiculo.getGeneratedKeys();
                if (rs.next()) {
                    idVehiculoGenerado = rs.getInt(1);
                } else {
                    throw new SQLException("Fallo al obtener el ID del Vehículo generado.");
                }
            }

            // 3. Insertar QR
            codigoQR = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 30); // Generar código único
            int estadoActivoId = 1; // ID 1 = 'Activo' (según tu script SQL)

            try (PreparedStatement stmtQR = conn.prepareStatement(sqlInsertQR)) {
                stmtQR.setString(1, codigoQR);
                stmtQR.setInt(2, idVehiculoGenerado);
                stmtQR.setInt(3, estadoActivoId);
                stmtQR.executeUpdate();
            }

            conn.commit(); // Confirmar la transacción
            return codigoQR;

        } catch (SQLException e) {
            System.err.println("Error en la transacción de registro (Cliente, Vehículo, QR). Haciendo Rollback: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // Deshacer si algo falla
                } catch (SQLException ex) {
                    System.err.println("Error al hacer Rollback: " + ex.getMessage());
                }
            }
            return null;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Restaurar autocommit
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
