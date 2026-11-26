package excepciones;
public class NumeroHabitacionInvalidoException extends RuntimeException {
    public NumeroHabitacionInvalidoException(String mensaje){super(mensaje);}
    public NumeroHabitacionInvalidoException(String mensaje,Throwable causa){super(mensaje,causa);}
}
