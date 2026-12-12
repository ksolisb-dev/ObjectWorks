package objectworks.vista.fx;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ListView;
import objectworks.controlador.ClienteController;
import objectworks.controlador.ReservaController;
import objectworks.modelo.Reserva;
import objectworks.modelo.Lista;

public class ClientesVista {

    private final ClienteController clienteController;
    private final ReservaController reservaController;

    @FXML private TextField txtBuscar;
    @FXML private TextField txtDni;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefono;
    @FXML private ListView<String> lista;
    @FXML private Label lblMensaje;

    public ClientesVista(ClienteController clienteController, ReservaController reservaController) {
        this.clienteController = clienteController;
        this.reservaController = reservaController;
    }

    //FXMLLoader lo llama después de rellenar los campos @FXML
    @FXML
    private void initialize() {
        listar();
    }

    @FXML
    private void listar() {
        try {
            mostrar(clienteController.listarClientes());
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void buscar() {
        try {
            mostrar(clienteController.buscarClientes(txtBuscar.getText()));
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void anadir() {
        try {
            clienteController.anadirCliente(txtDni.getText(), txtNombre.getText(), txtApellidos.getText(), txtEmail.getText(), txtTelefono.getText());
            listar();
            lblMensaje.setText("Cliente añadido correctamente");
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void modificar() {
        try {
            clienteController.modificarCliente(txtDni.getText(), txtNombre.getText(), txtApellidos.getText(), txtEmail.getText(), txtTelefono.getText());
            listar();
            lblMensaje.setText("Cliente modificado correctamente");
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void eliminar() {
        try {
            String datos = clienteController.verCliente(txtDni.getText());
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "Vas a eliminar: " + datos);
            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                clienteController.eliminarCliente(txtDni.getText());
                listar();
                lblMensaje.setText("Cliente eliminado correctamente");
            }
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void verReservas() {
        try {
            Lista<Reserva> reservas = reservaController.buscarReservaPorDni(txtDni.getText());
            lista.getItems().clear();
            for (Reserva reserva : reservas.getArrayList()) {
                lista.getItems().add(reserva.toString());
            }

            lblMensaje.setText(reservas.isEmpty() ? "No hay reservas para este cliente" : "");
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void mostrar(Lista<String> clientes) {
        lista.getItems().setAll(clientes.getArrayList());
        lblMensaje.setText(clientes.isEmpty() ? "No hay resultados" : "");
    }

    private void mostrarError(Exception e) {
        lblMensaje.setText("Error: " + e.getMessage());
    }
}
