package objectworks.vista.fx;

import objectworks.controlador.ClienteController;
import objectworks.controlador.HabitacionController;
import objectworks.controlador.ReservaController;
import objectworks.controlador.HotelController;

import java.time.LocalDate;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import objectworks.modelo.Habitacion;
import objectworks.modelo.Hotel;
import objectworks.modelo.Lista;
import objectworks.modelo.Reserva;
import objectworks.modelo.enums.EstadoReserva;
import objectworks.modelo.exceptions.DAOException;

public class ReservasVista {

    private final  ClienteController clienteController;
    private final HabitacionController habitacionController;
    private final ReservaController reservaController;
    private final HotelController hotelController;

    @FXML private TableView<Reserva> tablaReservas;


    @FXML private TableColumn<Reserva, Integer> colId;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colHotel;
    @FXML private TableColumn<Reserva, LocalDate> colEntrada;
    @FXML private TableColumn<Reserva, LocalDate> colSalida;
    @FXML private TableColumn<Reserva, Integer> colPersonas;
    @FXML private TableColumn<Reserva, Double> colImporte;
    @FXML private TableColumn<Reserva, EstadoReserva> colEstado;

    @FXML private Label lblMensaje;

    public ReservasVista(ReservaController reservaController, ClienteController clienteController, HotelController hotelController, HabitacionController habitacionController) {
        this.clienteController = clienteController;
        this.habitacionController = habitacionController;
        this.reservaController = reservaController;
        this.hotelController = hotelController;
    }

    @FXML
    private void initialize() {
        configurarColumnas();

        tablaReservas.setPlaceholder(
                new Label("No hay reservas registradas.")
        );

        listarReservas();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getId()));

        colCliente.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getCliente().getDni()));

        colHotel.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getHotel().getNombre()));

        colEntrada.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getFechaEntrada()));

        colSalida.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getFechaSalida()));

        colPersonas.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getNumPersonas()));

        colImporte.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getImporte()));

        colEstado.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getEstado()));
    }

    @FXML
    private void listarReservas() {
        try {
            Lista<Reserva> reservas = reservaController.listarReservas();

            tablaReservas.getItems().setAll(reservas.getArrayList());

            lblMensaje.setText("Total de reservas: " + reservas.size());

        } catch (DAOException e) {
            lblMensaje.setText(
                    "No se han podido cargar las reservas: " + e.getMessage()
            );
        }
    }

    @FXML
    private void crearReserva() {
        try {
            Lista<Reserva>
        }
    }
}
