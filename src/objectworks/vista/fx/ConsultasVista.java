package objectworks.vista.fx;

import java.time.LocalDate;
import java.util.Locale;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import objectworks.controlador.ConsultasController;
import objectworks.modelo.Habitacion;
import objectworks.modelo.Hotel;
import objectworks.modelo.Lista;
import objectworks.modelo.Reserva;
import objectworks.modelo.enums.EstadoReserva;
import objectworks.modelo.exceptions.DAOException;


public class ConsultasVista {

    private static final String POR_CLIENTE = "Cliente (DNI)";
    private static final String POR_HOTEL = "Hotel";
    private static final String POR_ENTRADA = "Fecha de entrada";
    private static final String POR_SALIDA = "Fecha de salida";
    private static final String POR_ESTADO = "Estado";

    private final ConsultasController consultasController;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDni;
    @FXML private ComboBox<Hotel> cmbHotel;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<EstadoReserva> cmbEstado;
    @FXML private TableView<Reserva> tablaResultados;
    @FXML private TableColumn<Reserva, Integer> colId;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colHotel;
    @FXML private TableColumn<Reserva, String> colHabitaciones;
    @FXML private TableColumn<Reserva, LocalDate> colEntrada;
    @FXML private TableColumn<Reserva, LocalDate> colSalida;
    @FXML private TableColumn<Reserva, Integer> colPersonas;
    @FXML private TableColumn<Reserva, String> colImporte;
    @FXML private TableColumn<Reserva, EstadoReserva> colEstado;

    @FXML private Label lblMensaje;

    public ConsultasVista(ConsultasController consultasController) {
        this.consultasController = consultasController;
    }

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarCriterios();
        cargarHoteles();

        tablaResultados.setPlaceholder(new Label("No existen reservas con esos datos."));

        mostrarTodas();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getId()));

        colCliente.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getCliente().getDni()
                        + " - " + celda.getValue().getCliente().getNombre()));

        colHotel.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getHotel().getNombre()));

        colHabitaciones.setCellValueFactory(celda ->
                new SimpleStringProperty(numerosHabitaciones(celda.getValue())));

        colEntrada.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getFechaEntrada()));

        colSalida.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getFechaSalida()));

        colPersonas.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getNumPersonas()));

        colImporte.setCellValueFactory(celda ->
                new SimpleStringProperty(formatearImporte(celda.getValue().getImporte())));

        colEstado.setCellValueFactory(celda ->
                new SimpleObjectProperty<>(celda.getValue().getEstado()));
    }

    private void configurarCriterios() {
        cmbTipo.getItems().setAll(POR_CLIENTE, POR_HOTEL, POR_ENTRADA, POR_SALIDA, POR_ESTADO);
        cmbEstado.getItems().setAll(EstadoReserva.values());

        cmbHotel.setConverter(new StringConverter<Hotel>() {
            @Override
            public String toString(Hotel hotel) {
                if (hotel == null) {
                    return "";
                }
                return hotel.getId() + " - " + hotel.getNombre() + " (" + hotel.getCiudad() + ")";
            }

            @Override
            public Hotel fromString(String texto) {
                return null;
            }
        });

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> actualizarCampoVisible());
        cmbTipo.setValue(POR_CLIENTE);
    }

    private void actualizarCampoVisible() {
        String tipo = cmbTipo.getValue();
        mostrar(txtDni, POR_CLIENTE.equals(tipo));
        mostrar(cmbHotel, POR_HOTEL.equals(tipo));
        mostrar(dpFecha, POR_ENTRADA.equals(tipo) || POR_SALIDA.equals(tipo));
        mostrar(cmbEstado, POR_ESTADO.equals(tipo));
    }

    @FXML
    private void buscar() {
        String tipo = cmbTipo.getValue();

        try {
            Lista<Reserva> resultado;
            String descripcion;

            switch (tipo) {
                case POR_CLIENTE:
                    resultado = consultasController.buscarReservasPorCliente(txtDni.getText());
                    descripcion = "del cliente " + txtDni.getText().trim().toUpperCase(Locale.ROOT);
                    break;

                case POR_HOTEL:
                    Hotel hotel = cmbHotel.getValue();
                    if (hotel == null) {
                        lblMensaje.setText("Selecciona un hotel.");
                        return;
                    }
                    resultado = consultasController.buscarReservasPorHotel(hotel.getId());
                    descripcion = "del hotel " + hotel.getNombre();
                    break;

                case POR_ENTRADA:
                    resultado = consultasController.buscarReservasPorFechaEntrada(dpFecha.getValue());
                    descripcion = "con entrada el " + dpFecha.getValue();
                    break;

                case POR_SALIDA:
                    resultado = consultasController.buscarReservasPorFechaSalida(dpFecha.getValue());
                    descripcion = "con salida el " + dpFecha.getValue();
                    break;

                case POR_ESTADO:
                    resultado = consultasController.buscarReservasPorEstado(cmbEstado.getValue());
                    descripcion = "en estado " + cmbEstado.getValue();
                    break;

                default:
                    lblMensaje.setText("Elige un tipo de búsqueda.");
                    return;
            }

            mostrarResultado(resultado, "Reservas " + descripcion);

        } catch (Exception e) {
            tablaResultados.getItems().clear();
            lblMensaje.setText("Error en la búsqueda: " + e.getMessage());
        }
    }

    @FXML
    private void mostrarTodas() {
        try {
            mostrarResultado(consultasController.listarTodasLasReservas(), "Todas las reservas");
        } catch (DAOException e) {
            tablaResultados.getItems().clear();
            lblMensaje.setText("No se han podido cargar las reservas: " + e.getMessage());
        }
    }

    private void cargarHoteles() {
        try {
            cmbHotel.getItems().setAll(consultasController.listarHoteles().getArrayList());
        } catch (DAOException e) {
            lblMensaje.setText("No se han podido cargar los hoteles: " + e.getMessage());
        }
    }

    private void mostrarResultado(Lista<Reserva> reservas, String titulo) {
        tablaResultados.getItems().setAll(reservas.getArrayList());

        double total = 0;
        for (Reserva reserva : reservas.getArrayList()) {
            if (reserva.getEstado() != EstadoReserva.CANCELADA) {
                total += reserva.getImporte();
            }
        }

        lblMensaje.setText(titulo + ": " + reservas.size() + " encontradas"
                + (reservas.isEmpty() ? "." : ". Importe total (sin canceladas): " + formatearImporte(total)));
    }

    private static void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private static String numerosHabitaciones(Reserva reserva) {
        StringBuilder numeros = new StringBuilder();
        for (Habitacion habitacion : reserva.getHabitaciones().getArrayList()) {
            if (numeros.length() > 0) {
                numeros.append(", ");
            }
            numeros.append(habitacion.getNumero());
        }
        return numeros.toString();
    }

    private static String formatearImporte(double importe) {
        return String.format(Locale.forLanguageTag("es-ES"), "%.2f €", importe);
    }
}
