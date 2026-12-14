package objectworks.vista.fx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import objectworks.controlador.HabitacionController;
import objectworks.modelo.Habitacion;
import objectworks.modelo.Lista;
import objectworks.modelo.enums.CategoriaHabitacion;
import objectworks.modelo.exceptions.DAOException;

import java.time.LocalDate;

public class HabitacionesVista {

    private final HabitacionController habitacionController;

    @FXML private TextField txtIdHotel;
    @FXML private ComboBox<CategoriaHabitacion> cmbCategoria;
    @FXML private TextField txtPersonas;
    @FXML private DatePicker dpEntrada;
    @FXML private DatePicker dpSalida;
    @FXML private TableView<Habitacion> tablaHabitaciones;
    @FXML private TableColumn<Habitacion, Integer> colId;
    @FXML private TableColumn<Habitacion, Integer> colHotel;
    @FXML private TableColumn<Habitacion, String> colNumero;
    @FXML private TableColumn<Habitacion, String> colPlanta;
    @FXML private TableColumn<Habitacion, Integer> colCapacidad;
    @FXML private TableColumn<Habitacion, CategoriaHabitacion> colCategoria;
    @FXML private TableColumn<Habitacion, Double> colPrecio;
    @FXML private Label lblTotal;

    public HabitacionesVista(HabitacionController habitacionController) {
        this.habitacionController = habitacionController;
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colHotel.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getIdHotel()).asObject());
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colPlanta.setCellValueFactory(new PropertyValueFactory<>("planta"));
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidad"));
        colCategoria.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getCategoria()));
        colPrecio.setCellValueFactory(cell -> new javafx.beans.property.SimpleDoubleProperty(cell.getValue().calcularPrecioNoche()).asObject());

        cmbCategoria.setItems(FXCollections.observableArrayList(CategoriaHabitacion.values()));
        cmbCategoria.getItems().add(0, null); // opción "todas"
    }

    @FXML
    private void listarTodas() {
        try {
            cargar(habitacionController.listarHabitaciones());
        } catch (DAOException e) {
            alerta("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void buscarPorHotel() {
        try {
            int id = Integer.parseInt(txtIdHotel.getText().trim());
            cargar(habitacionController.buscarPorHotel(id));
        } catch (NumberFormatException e) {
            alerta("ID de hotel no válido");
        } catch (DAOException e) {
            alerta("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void buscarPorCategoria() {
        CategoriaHabitacion cat = cmbCategoria.getValue();
        if (cat == null) {
            listarTodas();
            return;
        }
        try {
            cargar(habitacionController.buscarPorCategoria(cat));
        } catch (DAOException e) {
            alerta("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void buscarPorPersonas() {
        try {
            int personas = Integer.parseInt(txtPersonas.getText().trim());
            cargar(habitacionController.buscarPorNumPersonas(personas));
        } catch (NumberFormatException e) {
            alerta("Número de personas no válido");
        } catch (DAOException e) {
            alerta("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void buscarDisponibles() {
        LocalDate entrada = dpEntrada.getValue();
        LocalDate salida = dpSalida.getValue();
        if (entrada == null || salida == null) {
            alerta("Indica fechas de entrada y salida");
            return;
        }
        try {
            String idHotelTxt = txtIdHotel.getText().trim();
            Lista<Habitacion> resultado;
            if (idHotelTxt.isEmpty()) {
                resultado = habitacionController.buscarDisponibles(entrada, salida);
            } else {
                resultado = habitacionController.buscarDisponiblesPorHotel(
                        Integer.parseInt(idHotelTxt), entrada, salida);
            }
            cargar(resultado);
        } catch (NumberFormatException e) {
            alerta("ID de hotel no válido");
        } catch (DAOException e) {
            alerta("Error al buscar disponibles: " + e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        txtIdHotel.clear();
        txtPersonas.clear();
        cmbCategoria.setValue(null);
        dpEntrada.setValue(null);
        dpSalida.setValue(null);
        tablaHabitaciones.getItems().clear();
        lblTotal.setText("Total: 0");
    }

    private void cargar(Lista<Habitacion> lista) {
        if (lista == null) {
            lista = new Lista<>();
        }
        tablaHabitaciones.setItems(FXCollections.observableArrayList(lista.getArrayList()));
        lblTotal.setText("Total: " + lista.size());
    }

    private void alerta(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}