package patron;
import java.math.BigDecimal;
import java.time.LocalDate;
import modelo.*;
import excepciones.HabitacionOcupadaException;

public final class ReservaBuilder {
    @FunctionalInterface public interface Disponibilidad { boolean ocupada(Reserva reserva); }
    private final String huesped; private final Habitacion habitacion; private final LocalDate entrada,salida; private final int personas;
    private int id; private boolean desayuno,parqueadero,salidaTardia; private BigDecimal minibar=BigDecimal.ZERO;
    private Disponibilidad disponibilidad;
    public ReservaBuilder(String huesped,Habitacion habitacion,LocalDate entrada,LocalDate salida,int personas){
        this.huesped=huesped;this.habitacion=habitacion;this.entrada=entrada;this.salida=salida;this.personas=personas;
    }
    public ReservaBuilder id(int valor){id=valor;return this;}
    public ReservaBuilder desayuno(boolean valor){desayuno=valor;return this;}
    public ReservaBuilder parqueadero(boolean valor){parqueadero=valor;return this;}
    public ReservaBuilder salidaTardia(boolean valor){salidaTardia=valor;return this;}
    public ReservaBuilder minibar(BigDecimal valor){minibar=valor;return this;}
    public ReservaBuilder disponibilidad(Disponibilidad valor){disponibilidad=valor;return this;}
    public Reserva build(){
        // El constructor valida fechas, capacidad y demás datos antes de asignarlos.
        Reserva r=new Reserva(id,huesped,habitacion,entrada,salida,personas,desayuno,parqueadero,salidaTardia,minibar);
        if(disponibilidad!=null && disponibilidad.ocupada(r)) throw new HabitacionOcupadaException("La habitación ya tiene una reserva en esas fechas.");
        return r;
    }
}
