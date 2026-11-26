package persistencia;
import java.sql.*;
public final class Conexion {
    private Conexion(){}
    // Valores habituales de XAMPP. Cambiar aquí si el puerto o usuario local son distintos.
    private static final String URL="jdbc:mysql://localhost:3306/hotellibre?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO="root", CLAVE="";
    public static Connection abrir() throws SQLException {return DriverManager.getConnection(URL,USUARIO,CLAVE);}
}
