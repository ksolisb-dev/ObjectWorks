package objectworks.vista.fx;

import objectworks.controlador.ClienteController;
import objectworks.controlador.ReservaController;

public class ClientesVista {

    private final ClienteController clienteController;
    private final ReservaController reservaController;

    public ClientesVista(ClienteController clienteController, ReservaController reservaController) {
        this.clienteController = clienteController;
        this.reservaController = reservaController;
    }
}
