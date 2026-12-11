package objectworks.vista.fx;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import objectworks.controlador.HabitacionController;
import objectworks.controlador.HotelController;
import objectworks.modelo.Habitacion;
import objectworks.modelo.Hotel;
import objectworks.modelo.Lista;

/**
 * Vista JavaFX de la gestion de hoteles (Parte 2 - Producto 5).
 *
 * Solo se encarga de mostrar datos y recoger lo que escribe el usuario.
 * Toda la logica (validar, guardar, borrar...) la hace HotelController,
 * que es el mismo del Producto 4: el Modelo y el Controlador no cambian.
 */
public class HotelesVista {

    private final HotelController hotelController;
    // Lo recibe desde PrincipalVista; las habitaciones las leemos a traves del hotel
    private final HabitacionController habitacionController;

    // Elementos de hoteles.fxml (el nombre coincide con su fx:id)
    @FXML private TextField txtBuscarCiudad;

    @FXML private TableView<Hotel> tablaHoteles;
    @FXML private TableColumn<Hotel, Integer> colId;
    @FXML private TableColumn<Hotel, String> colNombre;
    @FXML private TableColumn<Hotel, String> colCiudad;
    @FXML private TableColumn<Hotel, String> colDireccion;
    @FXML private TableColumn<Hotel, Integer> colEstrellas;
    @FXML private TableColumn<Hotel, String> colTelefono;

    @FXML private TextField txtNombre;
    @FXML private TextField txtCiudad;
    @FXML private TextField txtDireccion;
    @FXML private Spinner<Integer> spEstrellas;
    @FXML private TextField txtTelefono;

    @FXML private ListView<String> listaHabitaciones;
    @FXML private Label lblMensaje;

    public HotelesVista(HotelController hotelController, HabitacionController habitacionController) {
        this.hotelController = hotelController;
        this.habitacionController = habitacionController;
    }

    // FXMLLoader lo llama despues de rellenar los campos @FXML
    @FXML
    private void initialize() {
        // Que dato del Hotel se ve en cada columna
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCiudad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCiudad()));
        colDireccion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDireccion()));
        colEstrellas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstrellas()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTelefono() == null ? "-" : c.getValue().getTelefono()));

        // Al hacer clic en un hotel de la tabla, sus datos pasan al formulario
        tablaHoteles.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, hotel) -> rellenarFormulario(hotel));

        listar();
    }

    @FXML
    private void listar() {
        try {
            mostrar(hotelController.listarHoteles());
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void buscarPorCiudad() {
        try {
            mostrar(hotelController.buscarHotelesPorCiudad(txtBuscarCiudad.getText()));
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void anadir() {
        try {
            int id = hotelController.altaHotel(txtNombre.getText(), txtCiudad.getText(),
                    txtDireccion.getText(), spEstrellas.getValue(), txtTelefono.getText());
            listar();
            limpiar();
            lblMensaje.setText("Hotel añadido correctamente con ID " + id);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void modificar() {
        Hotel seleccionado = hotelSeleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            hotelController.modificarHotel(seleccionado.getId(), txtNombre.getText(), txtCiudad.getText(),
                    txtDireccion.getText(), spEstrellas.getValue(), txtTelefono.getText());
            listar();
            lblMensaje.setText("Hotel modificado correctamente");
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void eliminar() {
        Hotel seleccionado = hotelSeleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            // Antes de pedir confirmacion, miramos si el hotel tiene habitaciones
            Hotel hotel = hotelController.verHotelConHabitaciones(seleccionado.getId());
            int numHabitaciones = hotel.getHabitaciones().size();
            if (numHabitaciones > 0) {
                lblMensaje.setText("No se puede eliminar '" + hotel.getNombre() + "': tiene "
                        + numHabitaciones + " habitaciones. Elimínalas antes desde Habitaciones.");
                return;
            }

            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                    "Vas a eliminar el hotel: " + hotel.getNombre());
            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                hotelController.eliminarHotel(hotel.getId());
                listar();
                limpiar();
                lblMensaje.setText("Hotel eliminado correctamente");
            }
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // Relacion 1:N: un hotel tiene muchas habitaciones
    @FXML
    private void verHabitaciones() {
        Hotel seleccionado = hotelSeleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            Hotel hotel = hotelController.verHotelConHabitaciones(seleccionado.getId());
            Lista<Habitacion> habitaciones = hotel.getHabitaciones();
            listaHabitaciones.getItems().clear();
            for (Habitacion habitacion : habitaciones.getArrayList()) {
                listaHabitaciones.getItems().add(describir(habitacion));
            }
            lblMensaje.setText(habitaciones.isEmpty()
                    ? "El hotel " + hotel.getNombre() + " no tiene habitaciones"
                    : "El hotel " + hotel.getNombre() + " tiene " + habitaciones.size() + " habitaciones");
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void limpiar() {
        tablaHoteles.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtCiudad.clear();
        txtDireccion.clear();
        spEstrellas.getValueFactory().setValue(3);
        txtTelefono.clear();
        listaHabitaciones.getItems().clear();
        lblMensaje.setText("");
    }

    // ---- Metodos de ayuda (solo los usa esta clase) ----

    private void mostrar(Lista<Hotel> hoteles) {
        tablaHoteles.getItems().setAll(hoteles.getArrayList());
        listaHabitaciones.getItems().clear();
        lblMensaje.setText(hoteles.isEmpty() ? "No hay resultados" : "");
    }

    private void rellenarFormulario(Hotel hotel) {
        if (hotel == null) {
            return;
        }
        txtNombre.setText(hotel.getNombre());
        txtCiudad.setText(hotel.getCiudad());
        txtDireccion.setText(hotel.getDireccion());
        spEstrellas.getValueFactory().setValue(hotel.getEstrellas());
        txtTelefono.setText(hotel.getTelefono() == null ? "" : hotel.getTelefono());
    }

    // Texto de una habitacion para la lista, por ejemplo:
    // "Hab. 101 · Planta 1 · ESTANDAR · 2 personas · 85,00 €/noche"
    private String describir(Habitacion habitacion) {
        return String.format("Hab. %s · Planta %s · %s · %d personas · %.2f €/noche",
                habitacion.getNumero(), habitacion.getPlanta(), habitacion.getCategoria(),
                habitacion.getCapacidad(), habitacion.getPrecioBaseNoche());
    }

    // Devuelve el hotel elegido en la tabla, o avisa si no hay ninguno
    private Hotel hotelSeleccionado() {
        Hotel hotel = tablaHoteles.getSelectionModel().getSelectedItem();
        if (hotel == null) {
            lblMensaje.setText("Primero selecciona un hotel de la tabla");
        }
        return hotel;
    }

    private void mostrarError(Exception e) {
        lblMensaje.setText("Error: " + e.getMessage());
    }
}