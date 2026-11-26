package excepciones;
public class MinibarInvalidoException extends RuntimeException {
    public MinibarInvalidoException(String mensaje){super(mensaje);}
    public MinibarInvalidoException(String mensaje,Throwable causa){super(mensaje,causa);}
}
