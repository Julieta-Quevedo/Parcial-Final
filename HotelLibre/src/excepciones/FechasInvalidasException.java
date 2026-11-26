package excepciones;
public class FechasInvalidasException extends RuntimeException {
    public FechasInvalidasException(String mensaje){super(mensaje);}
    public FechasInvalidasException(String mensaje,Throwable causa){super(mensaje,causa);}
}
