package org.example.controlador;


import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import org.example.modelo.Cliente;
import org.example.modelo.VehiculoDAO;
import org.example.util.GeneradorQR;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;

public class RegistroVehiculoController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtPlaca;
    @FXML private ComboBox<String> cmbTipoCliente;
    @FXML private ComboBox<String> cmbTipoVehiculo;
    @FXML private ImageView imgQR;
    @FXML private Label lblCodigoQR;

    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    // Mapeo de valores de ComboBox a IDs de la DB (Valores de tu script SQL)
    private final Map<String, Integer> tipoClienteMap = new HashMap<>();
    private final Map<String, Integer> tipoVehiculoMap = new HashMap<>();

    @FXML
    public void initialize() {
        // Inicializar mapeos
        tipoClienteMap.put("Estudiante", 1);
        tipoClienteMap.put("Docente", 2);
        tipoClienteMap.put("Administracion", 3);
        // ... añadir el resto

        tipoVehiculoMap.put("Motocicleta", 1);
        tipoVehiculoMap.put("Automovil", 2);

        // Cargar ComboBoxes
        cmbTipoCliente.setItems(FXCollections.observableArrayList(tipoClienteMap.keySet()));
        cmbTipoVehiculo.setItems(FXCollections.observableArrayList(tipoVehiculoMap.keySet()));

        // Seleccionar valores por defecto (opcional)
        cmbTipoCliente.getSelectionModel().selectFirst();
        cmbTipoVehiculo.getSelectionModel().selectFirst();
    }

    @FXML
    private void registrarVehiculo() {
        String nombre = txtNombre.getText();
        String apellido = txtApellido.getText();
        String correo = txtCorreo.getText();
        String telefono = txtTelefono.getText();
        String placa = txtPlaca.getText().toUpperCase();

        String tipoClienteSel = cmbTipoCliente.getSelectionModel().getSelectedItem();
        String tipoVehiculoSel = cmbTipoVehiculo.getSelectionModel().getSelectedItem();

        // Validaciones básicas
        if (nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || placa.isEmpty() || tipoClienteSel == null || tipoVehiculoSel == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Validación", "Todos los campos son obligatorios.");
            return;
        }

        try {
            int idTipoCliente = tipoClienteMap.get(tipoClienteSel);
            int idTipoVehiculo = tipoVehiculoMap.get(tipoVehiculoSel);

            Cliente nuevoCliente = new Cliente(0, nombre, apellido, correo, telefono, idTipoCliente);

            // Llamar al DAO para la transacción completa
            String codigoQR = vehiculoDAO.registrarVehiculoYGenerarQR(nuevoCliente, placa, idTipoVehiculo);

            if (codigoQR != null) {
                // Generar y mostrar el QR en la interfaz
                Image qrImage = GeneradorQR.generarQRImage(codigoQR, 200, 200);
                imgQR.setImage(qrImage);
                lblCodigoQR.setText(codigoQR);

                mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso",
                        "Cliente, Vehículo y QR registrado(s) correctamente.\nPlaca: " + placa + "\nCódigo QR: " + codigoQR);
                limpiarCampos();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "Fallo al registrar el Cliente/Vehículo/QR. Verifique logs y unicidad de Placa/Correo.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error General", "Ocurrió un error inesperado: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtApellido.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        txtPlaca.clear();
        // imgQR.setImage(null); // Opcional: limpiar la imagen
        lblCodigoQR.setText("[QR estará aquí]");
        cmbTipoCliente.getSelectionModel().selectFirst();
        cmbTipoVehiculo.getSelectionModel().selectFirst();
    }
}