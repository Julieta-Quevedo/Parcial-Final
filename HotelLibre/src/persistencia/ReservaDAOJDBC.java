package persistencia;
import java.sql.*;
import java.time.*;
import java.util.*;
import modelo.*;
import patron.ReservaBuilder;
import excepciones.*;

public final class ReservaDAOJDBC implements ReservaDAO {
    private static final String SELECT="SELECT r.*, h.numero, h.piso, h.tipo, h.capacidad FROM reservas r JOIN habitaciones h ON r.numero_habitacion=h.numero";
    private static AccesoDatosException error(SQLException e){return new AccesoDatosException("Error de base de datos: "+e.getMessage(),e);}
    private Habitacion habitacion(ResultSet rs) throws SQLException {
        int n=rs.getInt("numero"),p=rs.getInt("piso");
        // La selección de tipo solo reconstruye objetos; el precio es polimórfico.
        return switch(rs.getString("tipo")){
            case "SENCILLA" -> new Sencilla(n,p); case "DOBLE" -> new Doble(n,p); case "SUITE" -> new Suite(n,p);
            default -> throw new SQLException("Tipo de habitación desconocido.");
        };
    }
    private Reserva reserva(ResultSet rs) throws SQLException {
        return new ReservaBuilder(rs.getString("huesped"),habitacion(rs),rs.getDate("fecha_entrada").toLocalDate(),rs.getDate("fecha_salida").toLocalDate(),rs.getInt("personas"))
            .id(rs.getInt("id")).desayuno(rs.getBoolean("desayuno")).parqueadero(rs.getBoolean("parqueadero"))
            .salidaTardia(rs.getBoolean("salida_tardia")).minibar(rs.getBigDecimal("minibar")).build();
    }
    public List<Habitacion> listarHabitaciones(){
        List<Habitacion> lista=new ArrayList<>();
        try(Connection c=Conexion.abrir(); PreparedStatement ps=c.prepareStatement("SELECT * FROM habitaciones ORDER BY numero"); ResultSet rs=ps.executeQuery()){
            while(rs.next()) lista.add(habitacion(rs)); return lista;
        }catch(SQLException e){throw error(e);}
    }
    private List<Reserva> consultar(String filtro,LocalDate... fechas){
        List<Reserva> lista=new ArrayList<>();
        try(Connection c=Conexion.abrir(); PreparedStatement ps=c.prepareStatement(SELECT+filtro+" ORDER BY r.id")){
            for(int i=0;i<fechas.length;i++) ps.setDate(i+1,java.sql.Date.valueOf(fechas[i]));
            try(ResultSet rs=ps.executeQuery()){while(rs.next()) lista.add(reserva(rs));} return lista;
        }catch(SQLException e){throw error(e);}
    }
    public List<Reserva> listar(){return consultar("");}
    public List<Reserva> ocupadasEn(LocalDate fecha){return consultar(" WHERE r.fecha_entrada<=? AND r.fecha_salida>?",fecha,fecha);}
    public Map<String,Long> ingresosPorTipo(YearMonth mes){
        Map<String,Long> totales=new LinkedHashMap<>();
        for(String tipo:List.of("SENCILLA","DOBLE","SUITE")) totales.put(tipo,0L);
        for(Reserva r:consultar(" WHERE r.fecha_entrada<? AND r.fecha_salida>?",mes.plusMonths(1).atDay(1),mes.atDay(1)))
            totales.merge(r.getHabitacion().getTipo(),r.alojamientoMes(mes),Long::sum);
        return totales;
    }
    private boolean ocupada(Connection c,Reserva r) throws SQLException {
        String sql="SELECT id FROM reservas WHERE numero_habitacion=? AND fecha_entrada<? AND fecha_salida>? AND id<>?";
        try(PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,r.getHabitacion().getNumero());ps.setDate(2,java.sql.Date.valueOf(r.getSalida()));ps.setDate(3,java.sql.Date.valueOf(r.getEntrada()));ps.setInt(4,r.getId());
            try(ResultSet rs=ps.executeQuery()){return rs.next();}
        }
    }
    public boolean ocupada(Reserva r){try(Connection c=Conexion.abrir()){return ocupada(c,r);}catch(SQLException e){throw error(e);}}
    private void parametros(PreparedStatement ps,Reserva r) throws SQLException {
        ps.setString(1,r.getHuesped());ps.setInt(2,r.getHabitacion().getNumero());ps.setDate(3,java.sql.Date.valueOf(r.getEntrada()));ps.setDate(4,java.sql.Date.valueOf(r.getSalida()));
        ps.setInt(5,r.getPersonas());ps.setBoolean(6,r.isDesayuno());ps.setBoolean(7,r.isParqueadero());ps.setBoolean(8,r.isSalidaTardia());ps.setBigDecimal(9,r.getMinibar());
    }
    public void guardar(Reserva r){escribir(r,false);}
    public void editar(Reserva r){escribir(r,true);}
    private void escribir(Reserva r,boolean editar){
        String sql=editar?"UPDATE reservas SET huesped=?,numero_habitacion=?,fecha_entrada=?,fecha_salida=?,personas=?,desayuno=?,parqueadero=?,salida_tardia=?,minibar=? WHERE id=?":"INSERT INTO reservas(huesped,numero_habitacion,fecha_entrada,fecha_salida,personas,desayuno,parqueadero,salida_tardia,minibar) VALUES(?,?,?,?,?,?,?,?,?)";
        try(Connection c=Conexion.abrir()){
            c.setAutoCommit(false);
            try {
                // Serializa guardados para la misma habitación y vuelve a comprobar el cruce.
                try(PreparedStatement lock=c.prepareStatement("SELECT numero FROM habitaciones WHERE numero=? FOR UPDATE")){
                    lock.setInt(1,r.getHabitacion().getNumero());try(ResultSet rs=lock.executeQuery()){if(!rs.next()) throw new DatosInvalidosException("La habitación no existe.");}
                }
                if(ocupada(c,r)) throw new HabitacionOcupadaException("La habitación ya tiene una reserva en esas fechas.");
                try(PreparedStatement ps=c.prepareStatement(sql)){
                    parametros(ps,r);if(editar) ps.setInt(10,r.getId());
                    if(ps.executeUpdate()!=1) throw new DatosInvalidosException("No se pudo guardar el registro.");
                }
                c.commit();
            }catch(SQLException | RuntimeException e){try{c.rollback();}catch(SQLException ex){e.addSuppressed(ex);}throw e;}
        }catch(SQLException e){throw error(e);}
    }
    public void eliminar(int id){
        try(Connection c=Conexion.abrir();PreparedStatement ps=c.prepareStatement("DELETE FROM reservas WHERE id=?")){
            ps.setInt(1,id);if(ps.executeUpdate()!=1) throw new DatosInvalidosException("La reserva ya no existe.");
        }catch(SQLException e){throw error(e);}
    }
}
