package objectworks.vista.fx;

import objectworks.controlador.ClienteController;
import objectworks.controlador.HabitacionController;
import objectworks.controlador.ReservaController;
import objectworks.controlador.HotelController;

public class ReservasVista {

    private final  ClienteController clienteController;
    private final HabitacionController habitacionController;
    private final ReservaController reservaController;
    private final HotelController hotelController;

    public ReservasVista(ReservaController reservaController, ClienteController clienteController, HotelController hotelController, HabitacionController habitacionController) {
        this.clienteController = clienteController;
        this.habitacionController = habitacionController;
        this.reservaController = reservaController;
        this.hotelController = hotelController;
    }
}
