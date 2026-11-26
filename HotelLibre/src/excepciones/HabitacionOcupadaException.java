package excepciones;
public class HabitacionOcupadaException extends RuntimeException {
    public HabitacionOcupadaException(String mensaje){super(mensaje);}
    public HabitacionOcupadaException(String mensaje,Throwable causa){super(mensaje,causa);}
}
