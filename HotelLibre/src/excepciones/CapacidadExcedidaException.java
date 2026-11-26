package excepciones;
public class CapacidadExcedidaException extends RuntimeException {
    public CapacidadExcedidaException(String mensaje){super(mensaje);}
    public CapacidadExcedidaException(String mensaje,Throwable causa){super(mensaje,causa);}
}
