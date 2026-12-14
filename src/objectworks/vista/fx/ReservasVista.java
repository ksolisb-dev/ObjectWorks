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

    // ===== FXML RESERVAS =====

    // Listado inicial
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

    // Formulario

    @FXML private TextField txtDni;
    @FXML private ComboBox<Hotel> cmbHotel;
    @FXML private DatePicker dpEntrada;
    @FXML private DatePicker dpSalida;
    @FXML private TextField txtPersonas;

    @FXML private TableView<Habitacion> tablaDisponibles;

    @FXML private TableColumn<Habitacion, String> colHabNumero;
    @FXML private TableColumn<Habitacion, String> colHabCategoria;
    @FXML private TableColumn<Habitacion, Integer> colHabCapacidad;
    @FXML private TableColumn<Habitacion, Double> colHabPrecio;

    @FXML private Label lblFormulario;


    // ===== CONSTRUCTOR =====
    public ReservasVista(ReservaController reservaController, ClienteController clienteController, HotelController hotelController, HabitacionController habitacionController) {
        this.clienteController = clienteController;
        this.habitacionController = habitacionController;
        this.reservaController = reservaController;
        this.hotelController = hotelController;
    }

    // ===== CONFIGURACIÓN FX =====
    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFormulario();

        tablaReservas.setPlaceholder(
                new Label("No hay reservas registradas.")
        );

        listarReservas();
        cargarHoteles();
    }

    /**
     * Configuración base de las columnas del listado principal (pestaña Listado)
     */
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

    /**
     * Configuración base de la pestaña de Formulario
     */
    private void configurarFormulario() {
        colHabNumero.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getNumero()));

        colHabCategoria.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        celda.getValue().getCategoria().name()
                ));

        colHabCapacidad.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getCapacidad()));

        colHabPrecio.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().calcularPrecioNoche()));

        tablaDisponibles.setPlaceholder(
                new Label("Sin habitaciones para mostrar.")
        );

        tablaDisponibles.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE); // Nos permite elegir varias habitaciones

        cmbHotel.setConverter(new StringConverter<Hotel>() { // Obtenemos el hotel en forma de String
            @Override
            public String toString(Hotel hotel) {
                if (hotel == null) {
                    return "";
                }

                return hotel.getId() + " - " + hotel.getNombre()
                        + " (" + hotel.getCiudad() + ")";
            }

            @Override
            public Hotel fromString(String texto) {
                return null;
            }
        });

        // Listeners
        // Reaccionan a los cambios. Si se cambia el hotel o las fechas descartamos los resultados anteriores.
        cmbHotel.valueProperty().addListener(
                (observable, anterior, nuevo) -> invalidarDisponibilidad()
        );

        dpEntrada.valueProperty().addListener(
                (observable, anterior, nueva) -> invalidarDisponibilidad()
        );

        dpSalida.valueProperty().addListener(
                (observable, anterior, nueva) -> invalidarDisponibilidad()
        );
    }

    // ===== METOD0S RESERVAS =====
    @FXML
    /**
     * Lista todas las reservas
     */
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
    /**
     * Consulta la disponibilidad de las habitaciones de un hotel y las fechas seleccionadas
     */
    private void buscarDisponibles() {
        invalidarDisponibilidad();

        Hotel hotel = cmbHotel.getValue();
        LocalDate entrada = dpEntrada.getValue();
        LocalDate salida = dpSalida.getValue();

        if (hotel == null) {
            lblFormulario.setText("Selecciona un hotel.");
            return;
        }

        if (entrada == null || salida == null) {
            lblFormulario.setText("Indica las fechas de entrada y salida.");
            return;
        }

        if (!salida.isAfter(entrada)) {
            lblFormulario.setText(
                    "La salida debe ser posterior a la entrada."
            );
            return;
        }

        try {
            Lista<Habitacion> disponibles =
                    habitacionController.buscarDisponiblesPorHotel(
                            hotel.getId(), entrada, salida
                    );

            tablaDisponibles.getItems().setAll(
                    disponibles.getArrayList()
            );

            lblFormulario.setText(
                    disponibles.isEmpty()
                            ? "No hay habitaciones disponibles para esas fechas."
                            : "Habitaciones disponibles: " + disponibles.size()
            );

        } catch (DAOException e) {
            lblFormulario.setText(
                    "No se ha podido consultar la disponibilidad: "
                            + e.getMessage()
            );
        }
    }


    // ===== METOD0S AUXILIARES =====

    /**
     * Obtiene todos los hoteles
     */
    private void cargarHoteles() {
        try {
            Lista<Hotel> hoteles = hotelController.listarHoteles();

            cmbHotel.getItems().setAll(hoteles.getArrayList());

            lblFormulario.setText(
                    hoteles.isEmpty() ? "No hay hoteles registrados." : ""
            );

        } catch (DAOException e) {
            lblFormulario.setText(
                    "No se han podido cargar los hoteles: " + e.getMessage()
            );
        }
    }

    /**
     * Descarta los resultados de cualquier búsqueda
     */
    private void invalidarDisponibilidad() {
        tablaDisponibles.getSelectionModel().clearSelection();
        tablaDisponibles.getItems().clear();

        lblFormulario.setText(
                "Busca disponibilidad para el hotel y las fechas seleccionadas."
        );
    }
}
