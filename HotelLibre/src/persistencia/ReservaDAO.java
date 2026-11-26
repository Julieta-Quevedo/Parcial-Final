package persistencia;
import modelo.*;
import java.time.*;
import java.util.*;
public interface ReservaDAO {
    List<Habitacion> listarHabitaciones();
    List<Reserva> listar();
    void guardar(Reserva reserva);
    void editar(Reserva reserva);
    void eliminar(int id);
    boolean ocupada(Reserva reserva);
    List<Reserva> ocupadasEn(LocalDate fecha);
    Map<String,Long> ingresosPorTipo(YearMonth mes);
}
