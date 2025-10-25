package org.example.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    protected void iniciarSesion() {
        String usuario = txtUsuario.getText();
        String password = txtPassword.getText();

        // Validación simple (puedes cambiarlo por consulta a tu base de datos)
        if (usuario.equals("vigilante") && password.equals("123")) {
            showAlert(Alert.AlertType.INFORMATION, "Éxito", "Bienvenido, vigilante.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error de Login", "Usuario o contraseña incorrectos.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
