package objectworks.vista.fx;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import objectworks.controlador.ClienteController;
import objectworks.controlador.ConsultasController;
import objectworks.controlador.HabitacionController;
import objectworks.controlador.HotelController;
import objectworks.controlador.ReservaController;
import objectworks.modelo.dao.DAOFactory;

public class App extends Application {

    private DAOFactory factory;

    @Override
    public void start(Stage stage) throws IOException {
        //Patrón Factory: el único sitio donde se elige como se guardan los datos
        factory = DAOFactory.getDAOFactory(DAOFactory.JPA);

        if (!factory.probarConexion()) {
            mostraErrorConexion();
            return;
        }

        PrincipalVista principalVista = new PrincipalVista (
                new ClienteController(factory),
                new ReservaController(factory),
                new HotelController(factory),
                new HabitacionController(factory),
                new ConsultasController(factory)
        );

        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/objectworks/vista/principal.fxml"));
        cargador.setControllerFactory(tipo -> principalVista);
        Parent raiz = cargador.load();

        stage.setTitle("ObjectWorks - Gestión de Hoteles");
        stage.setScene(new Scene(raiz, 900, 600));
        stage.show();
    }

    @Override
    public void stop() {
        if (factory != null) {
            factory.cerrar();
        }
    }

    private void mostraErrorConexion() {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText("No se ha podido conectar con la base de datos de MySQL");
        alerta.setContentText("Comprueba que MySQL esta arrancado, que has ejecutado sql/objectworks_bd.sql"
                + "y que el fichero db.properties tiene tu usuario y contraseña");
        alerta.showAndWait();
    }
}
