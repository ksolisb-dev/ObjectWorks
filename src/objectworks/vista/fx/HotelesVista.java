package objectworks.vista.fx;

import objectworks.controlador.HabitacionController;
import objectworks.controlador.HotelController;

public class HotelesVista {

    private final HotelController hotelController;
    private final HabitacionController habitacionController;

    public HotelesVista(HotelController hotelController, HabitacionController habitacionController) {
        this.hotelController = hotelController;
        this.habitacionController = habitacionController;
    }
}
