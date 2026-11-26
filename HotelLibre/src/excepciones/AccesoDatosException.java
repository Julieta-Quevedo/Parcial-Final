package excepciones;
public class AccesoDatosException extends RuntimeException {
    public AccesoDatosException(String mensaje){super(mensaje);}
    public AccesoDatosException(String mensaje,Throwable causa){super(mensaje,causa);}
}
