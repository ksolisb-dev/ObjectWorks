package objectworks.vista.fx;

import objectworks.controlador.ClienteController;
import objectworks.controlador.HabitacionController;
import objectworks.controlador.ReservaController;
import objectworks.controlador.HotelController;

import java.time.LocalDate;
import java.util.Locale;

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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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

    // Crear reserva

    @FXML private Button btnCrear;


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

    @FXML
    /**
     * Crea una reserva
     */
    private void crearReserva() {
        btnCrear.setDisable(true);

        try {
            // Recoge los valores del formulario.
            String dni = txtDni.getText().trim().toUpperCase(Locale.ROOT);
            Hotel hotel = cmbHotel.getValue();
            LocalDate entrada = dpEntrada.getValue();
            LocalDate salida = dpSalida.getValue();

            // Comprueba los campos obligatorios.
            if (dni.isEmpty()) {
                lblFormulario.setText("Introduce el DNI del cliente.");
                return;
            }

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

            int personas = Integer.parseInt(txtPersonas.getText().trim());

            if (personas <= 0) {
                lblFormulario.setText(
                        "El número de personas debe ser mayor que cero."
                );
                return;
            }

            // Copia las habitaciones seleccionadas a nuestra Lista.
            Lista<Habitacion> seleccionadas = new Lista<>();
            long capacidadTotal = 0;
            StringBuilder numerosHabitaciones = new StringBuilder();

            for (Habitacion habitacion
                    : tablaDisponibles.getSelectionModel().getSelectedItems()) {

                seleccionadas.add(habitacion);
                capacidadTotal += habitacion.getCapacidad();

                if (numerosHabitaciones.length() > 0) {
                    numerosHabitaciones.append(", ");
                }

                numerosHabitaciones.append(habitacion.getNumero());
            }

            if (seleccionadas.isEmpty()) {
                lblFormulario.setText(
                        "Busca disponibilidad y selecciona al menos una habitación."
                );
                return;
            }

            if (personas > capacidadTotal) {
                lblFormulario.setText(
                        "Las habitaciones seleccionadas admiten un máximo de "
                                + capacidadTotal + " personas."
                );
                return;
            }

            // Comprueba que el cliente existe.
            String datosCliente = clienteController.verCliente(dni);

            // Muestra el resumen y solicita confirmación.
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.initOwner(tablaDisponibles.getScene().getWindow());
            confirmacion.setTitle("Crear reserva");
            confirmacion.setHeaderText("Confirma los datos de la reserva");

            confirmacion.setContentText(
                    "Cliente: " + datosCliente
                            + "\nHotel: " + hotel.getNombre()
                            + "\nEntrada: " + entrada
                            + "\nSalida: " + salida
                            + "\nPersonas: " + personas
                            + "\nHabitaciones: " + numerosHabitaciones
            );

            ButtonType respuesta =
                    confirmacion.showAndWait().orElse(ButtonType.CANCEL);

            if (respuesta != ButtonType.OK) {
                lblFormulario.setText(
                        "Creación descartada. Puedes revisar el formulario."
                );
                return;
            }

            // Reutiliza la operación de creación de la P4.
            Reserva creada = reservaController.crearReserva(
                    dni,
                    hotel.getId(),
                    entrada,
                    salida,
                    personas,
                    seleccionadas
            );

            // Prepara otra creación y actualiza el listado.
            limpiarFormulario();
            listarReservas();

            lblFormulario.setText(String.format(
                    Locale.forLanguageTag("es-ES"),
                    "Reserva %d creada correctamente. Importe: %.2f",
                    creada.getId(),
                    creada.getImporte()
            ));

        } catch (NumberFormatException e) {
            lblFormulario.setText(
                    "Introduce un número entero válido en Personas."
            );

        } catch (Exception e) {
            lblFormulario.setText(
                    "No se ha completado la creación: " + e.getMessage()
            );

        } finally {
            btnCrear.setDisable(false);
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

    @FXML
    /**
     * Limpia el formulario existente
     */
    private void limpiarFormulario() {
        txtDni.clear();
        txtPersonas.clear();

        cmbHotel.setValue(null);
        dpEntrada.setValue(null);
        dpSalida.setValue(null);

        tablaDisponibles.getSelectionModel().clearSelection();
        tablaDisponibles.getItems().clear();

        lblFormulario.setText("");
    }
}
