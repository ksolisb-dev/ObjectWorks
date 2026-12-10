package objectworks.vista.fx;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import objectworks.controlador.ClienteController;
import objectworks.controlador.HabitacionController;
import objectworks.controlador.HotelController;
import objectworks.controlador.ConsultasController;
import objectworks.controlador.ReservaController;

public class PrincipalVista {

    private final ClienteController clienteController;
    private final HabitacionController habitacionController;
    private final ConsultasController consultasController;
    private final ReservaController reservaController;
    private final HotelController hotelController;

    @FXML
    private StackPane contenido;

    public PrincipalVista(ClienteController clienteController, ReservaController reservaController, HotelController hotelController, HabitacionController habitacionController, ConsultasController consultasController) {
        this.clienteController = clienteController;
        this.reservaController = reservaController;
        this.hotelController = hotelController;
        this.habitacionController = habitacionController;
        this.consultasController = consultasController;
    }

    @FXML
    private void abrirClientes() {
        abrir("clientes.fxml");
    }

    @FXML
    private void abrirHabitaciones() {
        abrir("habitaciones.fxml");
    }

    @FXML
    private void abrirHoteles() {
        abrir("hoteles.fxml");
    }

    @FXML
    private void abrirConsultas() {
        abrir("consultas.fxml");
    }

    @FXML
    private void abrirReservas() {
        abrir("reservas.fxml");
    }

    //Se carga en cada clic, así la pantalla muestra los datos actualizados.
    private void abrir(String fxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/objectworks/vista/" + fxml));
            cargador.setControllerFactory(this::crearVista);
            contenido.getChildren().setAll(cargador.<javafx.scene.Node>load());
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "No se ha podido abrir la pantalla: " + e.getMessage()).showAndWait();
        }
    }

    //Entrega a cada pantalla los controladores que necesita
    private Object crearVista(Class<?> tipo) {
        if (tipo == ClientesVista.class) {
            return new ClientesVista(clienteController, reservaController);
        }

        if (tipo == HotelesVista.class) {
            return new HotelesVista(hotelController, habitacionController);
        }

        if (tipo == HabitacionesVista.class) {
            return new HabitacionesVista(habitacionController);
        }

        if (tipo == ConsultasVista.class) {
            return new ConsultasVista(consultasController);
        }

        if (tipo == ReservasVista.class) {
            return new ReservasVista(reservaController, clienteController, hotelController, habitacionController);
        }

        throw new IllegalArgumentException("Pantalla desconocida: " + tipo.getSimpleName());
    }
}
